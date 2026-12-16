package com.klu.ecommerce;

import com.klu.ecommerce.dto.CheckoutRequest;
import com.klu.ecommerce.exception.InsufficientStockException;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderItem;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.model.PaymentMethod;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.model.SystemSetting;
import com.klu.ecommerce.pattern.factory.PaymentProcessorFactory;
import com.klu.ecommerce.pattern.observer.OrderEvent;
import com.klu.ecommerce.pattern.observer.OrderEventPublisher;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.pattern.strategy.FreeShippingOverThresholdStrategy;
import com.klu.ecommerce.pattern.strategy.PricingStrategySelector;
import com.klu.ecommerce.pattern.strategy.StandardPricingStrategy;
import com.klu.ecommerce.pattern.strategy.VipLoyaltyDiscountStrategy;
import com.klu.ecommerce.repository.CustomerUserRepository;
import com.klu.ecommerce.repository.OrderRepository;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.repository.SystemSettingRepository;
import com.klu.ecommerce.service.CartService;
import com.klu.ecommerce.service.OrderService;
import com.klu.ecommerce.service.SystemRulePersistenceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SystemRulesAndOrderLockingTest {

    @AfterEach
    void restoreSingletonDefaults() {
        SystemRuleManager.getInstance().updateRules(
                new BigDecimal("1500.00"),
                new BigDecimal("59.90"),
                new BigDecimal("0.10"),
                5,
                20
        );
    }

    @Test
    void loadOrInitializeRulesShouldPersistDefaultsWhenDatabaseIsEmpty() {
        AtomicReference<SystemSetting> savedRef = new AtomicReference<>();
        SystemSettingRepository repo = createSettingRepo(Optional.empty(), savedRef);

        SystemRulePersistenceService service = new SystemRulePersistenceService(repo);
        service.loadOrInitializeRules();

        assertNotNull(savedRef.get());
        assertEquals(SystemSetting.DEFAULT_KEY, savedRef.get().getSettingKey());
        assertEquals(new BigDecimal("1500.00"), savedRef.get().getFreeShippingThreshold());
    }

    @Test
    void loadOrInitializeRulesShouldHydrateSingletonFromPersistedSetting() {
        SystemSetting stored = new SystemSetting();
        stored.setSettingKey(SystemSetting.DEFAULT_KEY);
        stored.setFreeShippingThreshold(new BigDecimal("2500.00"));
        stored.setStandardShippingFee(new BigDecimal("79.50"));
        stored.setVipDiscountRate(new BigDecimal("0.15"));
        stored.setLowStockThreshold(8);
        stored.setMaxQuantityPerItem(12);

        SystemSettingRepository repo = createSettingRepo(Optional.of(stored), new AtomicReference<>());
        SystemRulePersistenceService service = new SystemRulePersistenceService(repo);
        service.loadOrInitializeRules();

        SystemRuleManager manager = SystemRuleManager.getInstance();
        assertEquals(new BigDecimal("2500.00"), manager.getFreeShippingThreshold());
        assertEquals(new BigDecimal("79.50"), manager.getStandardShippingFee());
        assertEquals(new BigDecimal("0.15"), manager.getVipDiscountRate());
        assertEquals(8, manager.getLowStockThreshold());
        assertEquals(12, manager.getMaxQuantityPerItem());
    }

    @Test
    void updateAndPersistRulesShouldValidateAndSaveToRepository() {
        AtomicReference<SystemSetting> savedRef = new AtomicReference<>();
        SystemSettingRepository repo = createSettingRepo(Optional.empty(), savedRef);

        SystemRulePersistenceService service = new SystemRulePersistenceService(repo);

        assertThrows(IllegalArgumentException.class, () -> service.updateAndPersistRules(
                new BigDecimal("-10.00"),
                new BigDecimal("59.90"),
                new BigDecimal("0.10"),
                5,
                20
        ));
        assertNull(savedRef.get());

        SystemSetting saved = service.updateAndPersistRules(
                new BigDecimal("1999.00"),
                new BigDecimal("49.00"),
                new BigDecimal("0.12"),
                3,
                15
        );
        assertEquals(new BigDecimal("1999.00"), saved.getFreeShippingThreshold());
        assertEquals(new BigDecimal("1999.00"), SystemRuleManager.getInstance().getFreeShippingThreshold());
    }

    @Test
    void placeOrderShouldUseLockedProductQueryAndDeductStock() {
        CustomerUser customer = buildCustomer(1L);
        Product product = buildProduct(10L, 10, new BigDecimal("500.00"));
        Cart cart = buildCart(customer, product, 3);

        AtomicBoolean forUpdateCalled = new AtomicBoolean(false);
        AtomicBoolean plainFindByIdCalled = new AtomicBoolean(false);
        AtomicBoolean cartCleared = new AtomicBoolean(false);
        List<OrderEvent> publishedEvents = new ArrayList<>();

        ProductRepository productRepo = createProductRepo(product, forUpdateCalled, plainFindByIdCalled);
        OrderRepository orderRepo = createOrderRepo(null);
        CustomerUserRepository customerRepo = createCustomerRepo();
        CartService cartService = createCartServiceStub(cart, cartCleared);
        OrderEventPublisher publisher = createPublisherStub(publishedEvents);

        OrderService orderService = buildOrderService(orderRepo, productRepo, customerRepo, cartService, publisher);

        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("Kayalı Kampüsü No:1");
        request.setShippingCity("Kırklareli");
        request.setPaymentMethod(PaymentMethod.CREDIT_CARD);

        Order order = orderService.placeOrder(1L, request);

        assertTrue(forUpdateCalled.get());
        assertFalse(plainFindByIdCalled.get());
        assertEquals(7, product.getStockQuantity());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertTrue(cartCleared.get());
        assertEquals(1, publishedEvents.size());
    }

    @Test
    void placeOrderShouldRejectInsufficientStockUsingLockedQuery() {
        CustomerUser customer = buildCustomer(1L);
        Product product = buildProduct(10L, 2, new BigDecimal("500.00"));
        Cart cart = buildCart(customer, product, 5);

        AtomicBoolean forUpdateCalled = new AtomicBoolean(false);
        AtomicBoolean plainFindByIdCalled = new AtomicBoolean(false);
        AtomicBoolean cartCleared = new AtomicBoolean(false);
        List<OrderEvent> publishedEvents = new ArrayList<>();

        ProductRepository productRepo = createProductRepo(product, forUpdateCalled, plainFindByIdCalled);
        OrderRepository orderRepo = createOrderRepo(null);
        CustomerUserRepository customerRepo = createCustomerRepo();
        CartService cartService = createCartServiceStub(cart, cartCleared);
        OrderEventPublisher publisher = createPublisherStub(publishedEvents);

        OrderService orderService = buildOrderService(orderRepo, productRepo, customerRepo, cartService, publisher);

        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("Kayalı Kampüsü No:1");
        request.setShippingCity("Kırklareli");
        request.setPaymentMethod(PaymentMethod.CREDIT_CARD);

        assertThrows(InsufficientStockException.class, () -> orderService.placeOrder(1L, request));
        assertTrue(forUpdateCalled.get());
        assertEquals(2, product.getStockQuantity());
        assertFalse(cartCleared.get());
        assertTrue(publishedEvents.isEmpty());
    }

    @Test
    void cancelOrderShouldUseLockedProductQueryAndRestoreStock() {
        CustomerUser customer = buildCustomer(1L);
        customer.setTotalSpent(new BigDecimal("1059.90"));
        customer.setLoyaltyPoints(50);

        Product product = buildProduct(10L, 4, new BigDecimal("500.00"));

        Order order = new Order();
        order.setId(99L);
        order.setOrderNumber("KLU-CANCEL-1");
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(new BigDecimal("1059.90"));

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setProductNameSnapshot(product.getName());
        item.setQuantity(2);
        item.setUnitPrice(product.getPrice());
        item.setLineTotal(new BigDecimal("1000.00"));
        order.addItem(item);

        AtomicBoolean forUpdateCalled = new AtomicBoolean(false);
        AtomicBoolean plainFindByIdCalled = new AtomicBoolean(false);
        List<OrderEvent> publishedEvents = new ArrayList<>();

        ProductRepository productRepo = createProductRepo(product, forUpdateCalled, plainFindByIdCalled);
        OrderRepository orderRepo = createOrderRepo(order);
        CustomerUserRepository customerRepo = createCustomerRepo();
        CartService cartService = createCartServiceStub(null, new AtomicBoolean());
        OrderEventPublisher publisher = createPublisherStub(publishedEvents);

        OrderService orderService = buildOrderService(orderRepo, productRepo, customerRepo, cartService, publisher);
        Order cancelled = orderService.cancelOrderByCustomer(99L, 1L);

        assertTrue(forUpdateCalled.get());
        assertEquals(6, product.getStockQuantity());
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(0, customer.getLoyaltyPoints());
        assertEquals(1, publishedEvents.size());
    }

    private OrderService buildOrderService(OrderRepository orderRepo,
                                         ProductRepository productRepo,
                                         CustomerUserRepository customerRepo,
                                         CartService cartService,
                                         OrderEventPublisher publisher) {
        PricingStrategySelector selector = new PricingStrategySelector(List.of(
                new VipLoyaltyDiscountStrategy(),
                new FreeShippingOverThresholdStrategy(),
                new StandardPricingStrategy()
        ));
        return new OrderService(
                orderRepo,
                productRepo,
                customerRepo,
                cartService,
                selector,
                new PaymentProcessorFactory(),
                publisher
        );
    }

    private SystemSettingRepository createSettingRepo(Optional<SystemSetting> existing,
                                                    AtomicReference<SystemSetting> savedRef) {
        return (SystemSettingRepository) Proxy.newProxyInstance(
                SystemSettingRepository.class.getClassLoader(),
                new Class<?>[]{SystemSettingRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findBySettingKey" -> existing;
                    case "save" -> {
                        SystemSetting s = (SystemSetting) args[0];
                        savedRef.set(s);
                        yield s;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private ProductRepository createProductRepo(Product product,
                                                AtomicBoolean forUpdateCalled,
                                                AtomicBoolean plainFindByIdCalled) {
        return (ProductRepository) Proxy.newProxyInstance(
                ProductRepository.class.getClassLoader(),
                new Class<?>[]{ProductRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByIdForUpdate" -> {
                        forUpdateCalled.set(true);
                        yield Optional.of(product);
                    }
                    case "findById" -> {
                        plainFindByIdCalled.set(true);
                        yield Optional.of(product);
                    }
                    case "save" -> args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private OrderRepository createOrderRepo(Order existingOrder) {
        return (OrderRepository) Proxy.newProxyInstance(
                OrderRepository.class.getClassLoader(),
                new Class<?>[]{OrderRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByIdAndCustomerId" -> Optional.ofNullable(existingOrder);
                    case "save" -> args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private CustomerUserRepository createCustomerRepo() {
        return (CustomerUserRepository) Proxy.newProxyInstance(
                CustomerUserRepository.class.getClassLoader(),
                new Class<?>[]{CustomerUserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }

    private CartService createCartServiceStub(Cart cart, AtomicBoolean cleared) {
        return new CartService(null, null, null, null) {
            @Override
            public Cart getOrCreateCart(Long customerId) {
                return cart;
            }

            @Override
            public void clearCart(Long customerId) {
                cleared.set(true);
            }
        };
    }

    private OrderEventPublisher createPublisherStub(List<OrderEvent> events) {
        return new OrderEventPublisher(List.of()) {
            @Override
            public void publish(OrderEvent event) {
                events.add(event);
            }
        };
    }

    private CustomerUser buildCustomer(Long id) {
        CustomerUser c = new CustomerUser();
        c.setId(id);
        c.setUsername("musteri");
        c.setEmail("musteri@klu.edu.tr");
        c.setFullName("Ayşe Yılmaz");
        c.setActive(true);
        return c;
    }

    private Product buildProduct(Long id, int stock, BigDecimal price) {
        Category cat = new Category();
        cat.setId(1L);
        cat.setName("Elektronik");
        cat.setActive(true);

        Product p = new Product();
        p.setId(id);
        p.setName("Test Ürünü");
        p.setSku("TST-" + id);
        p.setStockQuantity(stock);
        p.setPrice(price);
        p.setActive(true);
        p.setCategory(cat);
        return p;
    }

    private Cart buildCart(CustomerUser customer, Product product, int quantity) {
        Cart cart = new Cart();
        cart.setCustomer(customer);
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        cart.getItems().add(item);
        return cart;
    }
}
