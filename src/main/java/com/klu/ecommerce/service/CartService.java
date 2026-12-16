package com.klu.ecommerce.service;

import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.InsufficientStockException;
import com.klu.ecommerce.exception.ResourceNotFoundException;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.CartItem;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.pattern.strategy.PricingBreakdown;
import com.klu.ecommerce.pattern.strategy.PricingStrategySelector;
import com.klu.ecommerce.repository.CartRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserService userService;
    private final ProductService productService;
    private final PricingStrategySelector pricingStrategySelector;

    public CartService(CartRepository cartRepository,
                       UserService userService,
                       ProductService productService,
                       PricingStrategySelector pricingStrategySelector) {
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.productService = productService;
        this.pricingStrategySelector = pricingStrategySelector;
    }

    @Transactional
    public Cart getOrCreateCart(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId).orElseGet(() -> {
            CustomerUser customer = userService.getCustomerById(customerId);
            Cart newCart = new Cart();
            newCart.setCustomer(customer);
            return cartRepository.save(newCart);
        });
        Hibernate.initialize(cart.getItems());
        Hibernate.initialize(cart.getCustomer());
        return cart;
    }

    @Transactional
    public void addItem(Long customerId, Long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessRuleException("Ürün adedi en az 1 olmalıdır.");
        }
        int maxAllowed = SystemRuleManager.getInstance().getMaxQuantityPerItem();
        Cart cart = getOrCreateCart(customerId);
        Product product = productService.getActiveProductById(productId);

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        int desiredQuantity = (existing != null ? existing.getQuantity() : 0) + quantity;
        if (desiredQuantity > maxAllowed) {
            throw new BusinessRuleException(
                    "Bir üründen tek seferde en fazla " + maxAllowed + " adet sepete eklenebilir.");
        }
        if (!product.hasEnoughStock(desiredQuantity)) {
            throw new InsufficientStockException(product.getName(), desiredQuantity, product.getStockQuantity());
        }

        if (existing != null) {
            existing.setQuantity(desiredQuantity);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(desiredQuantity);
            cart.getItems().add(item);
        }
        cartRepository.save(cart);
    }

    @Transactional
    public void updateQuantity(Long customerId, Long productId, int quantity) {
        if (quantity <= 0) {
            removeItem(customerId, productId);
            return;
        }
        int maxAllowed = SystemRuleManager.getInstance().getMaxQuantityPerItem();
        if (quantity > maxAllowed) {
            throw new BusinessRuleException(
                    "Bir üründen en fazla " + maxAllowed + " adet seçebilirsiniz.");
        }
        Cart cart = getOrCreateCart(customerId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sepette bu ürün bulunamadı."));

        Product product = item.getProduct();
        if (!product.isActive()) {
            throw new BusinessRuleException("Bu ürün satıştan kaldırıldığı için miktarı güncellenemez.");
        }
        if (!product.hasEnoughStock(quantity)) {
            throw new InsufficientStockException(product.getName(), quantity, product.getStockQuantity());
        }
        item.setQuantity(quantity);
        cartRepository.save(cart);
    }

    @Transactional
    public void removeItem(Long customerId, Long productId) {
        Cart cart = getOrCreateCart(customerId);
        cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart(Long customerId) {
        Cart cart = getOrCreateCart(customerId);
        cart.clearItems();
        cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public PricingBreakdown calculateCartPricing(Cart cart) {
        return pricingStrategySelector.evaluate(cart.getCustomer(), cart.calculateSubtotal());
    }
}
