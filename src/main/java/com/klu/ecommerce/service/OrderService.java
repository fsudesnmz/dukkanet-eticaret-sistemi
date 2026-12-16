package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.CheckoutRequest;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.InsufficientStockException;
import com.klu.ecommerce.exception.ResourceNotFoundException;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderItem;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.pattern.builder.OrderFilterCriteria;
import com.klu.ecommerce.pattern.factory.PaymentProcessor;
import com.klu.ecommerce.pattern.factory.PaymentProcessorFactory;
import com.klu.ecommerce.pattern.factory.PaymentResult;
import com.klu.ecommerce.pattern.observer.OrderEvent;
import com.klu.ecommerce.pattern.observer.OrderEventPublisher;
import com.klu.ecommerce.pattern.observer.OrderEventType;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.pattern.strategy.PricingBreakdown;
import com.klu.ecommerce.pattern.strategy.PricingStrategySelector;
import com.klu.ecommerce.repository.CustomerUserRepository;
import com.klu.ecommerce.repository.OrderRepository;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.repository.spec.OrderSpecifications;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerUserRepository customerUserRepository;
    private final CartService cartService;
    private final PricingStrategySelector pricingStrategySelector;
    private final PaymentProcessorFactory paymentProcessorFactory;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerUserRepository customerUserRepository,
                        CartService cartService,
                        PricingStrategySelector pricingStrategySelector,
                        PaymentProcessorFactory paymentProcessorFactory,
                        OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerUserRepository = customerUserRepository;
        this.cartService = cartService;
        this.pricingStrategySelector = pricingStrategySelector;
        this.paymentProcessorFactory = paymentProcessorFactory;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public Order placeOrder(Long customerId, CheckoutRequest request) {
        Cart cart = cartService.getOrCreateCart(customerId);
        if (cart.getItems().isEmpty()) {
            throw new BusinessRuleException("Sepetiniz boş. Sipariş oluşturmak için ürün ekleyiniz.");
        }

        CustomerUser customer = cart.getCustomer();
        if (!customer.canPlaceOrder()) {
            throw new BusinessRuleException("Hesabınız aktif olmadığı için sipariş veremezsiniz.");
        }

        // 1. Stok ve aktiflik doğrulaması
        // Eşzamanlı siparişlerde stok yarışını önlemek için @Version yerine PESSIMISTIC_WRITE
        // seçildi: şemaya versiyon kolonu eklemeden ve yeniden deneme döngüsü gerektirmeden
        // MySQL satır kilidiyle atomik stok kontrolü ve düşümü sağlar.
        Map<Long, Product> lockedProducts = new LinkedHashMap<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ürün bulunamadı."));
            if (!product.isActive() || !product.getCategory().isActive()) {
                throw new BusinessRuleException("'" + product.getName() + "' artık satışta değil.");
            }
            if (!product.hasEnoughStock(cartItem.getQuantity())) {
                throw new InsufficientStockException(
                        product.getName(), cartItem.getQuantity(), product.getStockQuantity());
            }
            lockedProducts.put(product.getId(), product);
        }

        // 2. Strategy Pattern ile fiyatlandırma hesabı
        PricingBreakdown pricing = pricingStrategySelector.evaluate(customer, cart.calculateSubtotal());

        // 3. Singleton Pattern ile tekil sipariş numarası üretimi
        String orderNumber = SystemRuleManager.getInstance().generateOrderNumber();

        // 4. Factory Method Pattern ile ödeme simülasyonu
        PaymentProcessor processor = paymentProcessorFactory.createProcessor(request.getPaymentMethod());
        PaymentResult paymentResult = processor.process(orderNumber, pricing.totalAmount());
        if (!paymentResult.success()) {
            throw new BusinessRuleException("Ödeme işlemi reddedildi: " + paymentResult.message());
        }

        // 5. Sipariş oluşturma ve stok düşümü
        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentReference(paymentResult.referenceCode());
        order.setShippingAddress(request.getShippingAddress().trim());
        order.setShippingCity(request.getShippingCity().trim());
        order.setCustomerNote(request.getCustomerNote() != null ? request.getCustomerNote().trim() : null);
        order.setSubtotalAmount(pricing.subtotal());
        order.setDiscountAmount(pricing.discountAmount());
        order.setShippingFee(pricing.shippingFee());
        order.setTotalAmount(pricing.totalAmount());
        order.setAppliedStrategy(pricing.strategyName());
        order.setOrderDate(LocalDateTime.now());

        for (CartItem cartItem : cart.getItems()) {
            Product product = lockedProducts.get(cartItem.getProduct().getId());
            product.decreaseStock(cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductNameSnapshot(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setLineTotal(cartItem.getLineTotal());
            order.addItem(orderItem);
        }

        customer.registerOrderSpend(pricing.totalAmount());
        customerUserRepository.save(customer);

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(customerId);

        // 6. Observer Pattern ile tüm dinleyicileri bilgilendir
        orderEventPublisher.publish(new OrderEvent(
                savedOrder,
                OrderEventType.ORDER_CREATED,
                null,
                OrderStatus.CREATED,
                customer.getUsername(),
                String.format("%s numaralı sipariş oluşturuldu. Ödeme: %s (%s). Toplam: %.2f TL",
                        savedOrder.getOrderNumber(),
                        processor.getChannelName(),
                        paymentResult.referenceCode(),
                        savedOrder.getTotalAmount())
        ));

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public Order getCustomerOrder(Long orderId, Long customerId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sipariş bulunamadı veya bu siparişi görüntüleme yetkiniz yok."));
        Hibernate.initialize(order.getItems());
        Hibernate.initialize(order.getEventLogs());
        return order;
    }

    @Transactional
    public Order cancelOrderByCustomer(Long orderId, Long customerId) {
        Order order = getCustomerOrder(orderId, customerId);
        if (!order.canCustomerCancel()) {
            throw new BusinessRuleException(String.format(
                    "'%s' durumundaki sipariş müşteri tarafından iptal edilemez.",
                    order.getStatus().getDisplayName()));
        }

        OrderStatus previous = order.getStatus();
        order.transitionTo(OrderStatus.CANCELLED);
        restoreStockAndLoyalty(order);
        Order saved = orderRepository.save(order);

        orderEventPublisher.publish(new OrderEvent(
                saved,
                OrderEventType.ORDER_CANCELLED,
                previous,
                OrderStatus.CANCELLED,
                order.getCustomer().getUsername(),
                String.format("Müşteri (%s) %s numaralı siparişi iptal etti; stoklar geri yüklendi.",
                        order.getCustomer().getUsername(), saved.getOrderNumber())
        ));

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Order> searchOrdersForAdmin(OrderFilterCriteria criteria) {
        return orderRepository.findAll(
                OrderSpecifications.fromCriteria(criteria),
                Sort.by(Sort.Direction.DESC, "orderDate")
        );
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı (ID: " + orderId + ")"));
        Hibernate.initialize(order.getItems());
        Hibernate.initialize(order.getEventLogs());
        return order;
    }

    @Transactional
    public Order updateOrderStatusByAdmin(Long orderId, OrderStatus targetStatus, String adminUsername) {
        Order order = getOrderById(orderId);
        OrderStatus previous = order.getStatus();

        // State Pattern üzerinden geçerlilik kontrolü ve geçiş
        order.transitionTo(targetStatus);

        if (targetStatus == OrderStatus.CANCELLED) {
            restoreStockAndLoyalty(order);
        }

        Order saved = orderRepository.save(order);
        OrderEventType eventType = (targetStatus == OrderStatus.CANCELLED)
                ? OrderEventType.ORDER_CANCELLED
                : OrderEventType.STATUS_CHANGED;

        orderEventPublisher.publish(new OrderEvent(
                saved,
                eventType,
                previous,
                targetStatus,
                adminUsername,
                String.format("Yönetici (%s) %s numaralı siparişin durumunu '%s' -> '%s' olarak güncelledi%s",
                        adminUsername,
                        saved.getOrderNumber(),
                        previous.getDisplayName(),
                        targetStatus.getDisplayName(),
                        targetStatus == OrderStatus.CANCELLED ? " ve stoklar geri yüklendi." : ".")
        ));

        return saved;
    }

    private void restoreStockAndLoyalty(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stok iadesi yapılacak ürün bulunamadı."));
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }
        CustomerUser customer = order.getCustomer();
        customer.revertOrderSpend(order.getTotalAmount());
        customerUserRepository.save(customer);
    }
}
