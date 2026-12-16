package com.klu.ecommerce;

import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.InvalidOrderStateException;
import com.klu.ecommerce.model.AdminUser;
import com.klu.ecommerce.model.BaseUser;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.model.PaymentMethod;
import com.klu.ecommerce.pattern.builder.OrderFilterCriteria;
import com.klu.ecommerce.pattern.builder.ProductFilterCriteria;
import com.klu.ecommerce.pattern.factory.CashOnDeliveryPaymentProcessor;
import com.klu.ecommerce.pattern.factory.CreditCardPaymentProcessor;
import com.klu.ecommerce.pattern.factory.PaymentProcessor;
import com.klu.ecommerce.pattern.factory.PaymentProcessorFactory;
import com.klu.ecommerce.pattern.factory.PaymentResult;
import com.klu.ecommerce.pattern.factory.UserFactory;
import com.klu.ecommerce.pattern.observer.AbstractOrderObserver;
import com.klu.ecommerce.pattern.observer.OrderEvent;
import com.klu.ecommerce.pattern.observer.OrderEventPublisher;
import com.klu.ecommerce.pattern.observer.OrderEventType;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.pattern.strategy.FreeShippingOverThresholdStrategy;
import com.klu.ecommerce.pattern.strategy.PricingBreakdown;
import com.klu.ecommerce.pattern.strategy.PricingStrategySelector;
import com.klu.ecommerce.pattern.strategy.StandardPricingStrategy;
import com.klu.ecommerce.pattern.strategy.VipLoyaltyDiscountStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsAndBusinessRulesTest {

    @Test
    void singletonShouldAlwaysReturnSameInstance() {
        SystemRuleManager first = SystemRuleManager.getInstance();
        SystemRuleManager second = SystemRuleManager.getInstance();
        assertSame(first, second);
        assertTrue(first.generateOrderNumber().startsWith("KLU-"));
    }

    @Test
    void abstractUserSubclassesShouldExhibitPolymorphicBehavior() {
        UserFactory factory = new UserFactory();
        BaseUser customer = factory.createCustomer("ali", "ali@klu.edu.tr", "hash", "Ali Kaya", null, "Adres", "Kırklareli");
        BaseUser admin = factory.createAdmin("adm", "adm@klu.edu.tr", "hash", "Admin", null, "IT", "ADM-99");

        assertInstanceOf(CustomerUser.class, customer);
        assertInstanceOf(AdminUser.class, admin);
        assertTrue(customer.canPlaceOrder());
        assertFalse(customer.canManageCatalog());
        assertFalse(admin.canPlaceOrder());
        assertTrue(admin.canManageCatalog());
        assertEquals("/", customer.getDashboardPath());
        assertEquals("/admin/dashboard", admin.getDashboardPath());
    }

    @Test
    void factoryShouldCreateAppropriatePaymentProcessors() {
        PaymentProcessorFactory factory = new PaymentProcessorFactory();
        PaymentProcessor cc = factory.createProcessor(PaymentMethod.CREDIT_CARD);
        PaymentProcessor cod = factory.createProcessor(PaymentMethod.CASH_ON_DELIVERY);

        assertInstanceOf(CreditCardPaymentProcessor.class, cc);
        assertInstanceOf(CashOnDeliveryPaymentProcessor.class, cod);

        PaymentResult result = cc.process("KLU-TEST-1", new BigDecimal("500.00"));
        assertTrue(result.success());
        assertTrue(result.referenceCode().startsWith("CC-"));

        assertThrows(BusinessRuleException.class,
                () -> cod.process("KLU-TEST-2", new BigDecimal("20000.00")));
    }

    @Test
    void statePatternShouldEnforceValidOrderTransitions() {
        Order order = new Order();
        order.setOrderNumber("KLU-STATE-1");
        order.setStatus(OrderStatus.CREATED);

        order.transitionTo(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        assertThrows(InvalidOrderStateException.class, () -> order.transitionTo(OrderStatus.DELIVERED));

        order.transitionTo(OrderStatus.PREPARING);
        order.transitionTo(OrderStatus.SHIPPED);
        assertFalse(order.canCustomerCancel());

        order.transitionTo(OrderStatus.DELIVERED);
        assertThrows(InvalidOrderStateException.class, () -> order.transitionTo(OrderStatus.CANCELLED));
    }

    @Test
    void strategySelectorShouldChooseCorrectPricingAlgorithm() {
        PricingStrategySelector selector = new PricingStrategySelector(List.of(
                new VipLoyaltyDiscountStrategy(),
                new FreeShippingOverThresholdStrategy(),
                new StandardPricingStrategy()
        ));

        CustomerUser normalCustomer = new CustomerUser();
        normalCustomer.setLoyaltyPoints(10);

        PricingBreakdown standard = selector.evaluate(normalCustomer, new BigDecimal("500.00"));
        assertEquals("Standart Kargo Fiyatlandırması", standard.strategyName());
        assertEquals(new BigDecimal("559.90"), standard.totalAmount());

        PricingBreakdown freeShipping = selector.evaluate(normalCustomer, new BigDecimal("2000.00"));
        assertEquals("Eşik Üstü Ücretsiz Kargo", freeShipping.strategyName());
        assertEquals(new BigDecimal("2000.00"), freeShipping.totalAmount());

        CustomerUser vipCustomer = new CustomerUser();
        vipCustomer.setLoyaltyPoints(600);
        PricingBreakdown vip = selector.evaluate(vipCustomer, new BigDecimal("2000.00"));
        assertEquals("VIP Sadakat İndirimi (%10)", vip.strategyName());
        assertEquals(new BigDecimal("1800.00"), vip.totalAmount());
    }

    @Test
    void observerShouldNotifyAllRegisteredListeners() {
        List<String> capturedMessages = new ArrayList<>();
        AbstractOrderObserver testObserver = new AbstractOrderObserver() {
            @Override
            protected void handleEvent(OrderEvent event, String formattedMessage) {
                capturedMessages.add(formattedMessage);
            }
        };

        OrderEventPublisher publisher = new OrderEventPublisher(List.of(testObserver));
        Order order = new Order();
        order.setOrderNumber("KLU-OBS-1");

        publisher.publish(new OrderEvent(
                order, OrderEventType.ORDER_CREATED, null, OrderStatus.CREATED, "musteri", null));

        assertEquals(1, capturedMessages.size());
        assertTrue(capturedMessages.get(0).contains("KLU-OBS-1"));
    }

    @Test
    void buildersShouldValidateAndBuildImmutableCriteria() {
        ProductFilterCriteria productCriteria = ProductFilterCriteria.builder()
                .keyword("  Klavye  ")
                .minPrice(new BigDecimal("100"))
                .maxPrice(new BigDecimal("5000"))
                .build();
        assertEquals("Klavye", productCriteria.getKeyword());

        assertThrows(IllegalArgumentException.class, () -> ProductFilterCriteria.builder()
                .minPrice(new BigDecimal("500"))
                .maxPrice(new BigDecimal("100"))
                .build());

        assertThrows(IllegalArgumentException.class, () -> OrderFilterCriteria.builder()
                .startDate(LocalDate.of(2026, 12, 15))
                .endDate(LocalDate.of(2026, 12, 10))
                .build());
    }
}
