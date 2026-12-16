package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.CheckoutRequest;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.PaymentMethod;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.CartService;
import com.klu.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(@AuthenticationPrincipal CustomUserDetails user,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getOrCreateCart(user.getId());
        if (cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Sepetiniz boş olduğu için ödeme adımına geçilemez.");
            return "redirect:/cart";
        }
        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setShippingAddress(cart.getCustomer().getDefaultAddress());
        checkoutRequest.setShippingCity(cart.getCustomer().getCity());

        model.addAttribute("cart", cart);
        model.addAttribute("pricing", cartService.calculateCartPricing(cart));
        model.addAttribute("checkoutRequest", checkoutRequest);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "customer/checkout";
    }

    @PostMapping("/orders/create")
    public String placeOrder(@AuthenticationPrincipal CustomUserDetails user,
                             @Valid @ModelAttribute("checkoutRequest") CheckoutRequest request,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getOrCreateCart(user.getId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cart);
            model.addAttribute("pricing", cartService.calculateCartPricing(cart));
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "customer/checkout";
        }
        try {
            Order order = orderService.placeOrder(user.getId(), request);
            redirectAttributes.addFlashAttribute("successMessage",
                    order.getOrderNumber() + " numaralı siparişiniz başarıyla oluşturuldu!");
            return "redirect:/orders/" + order.getId();
        } catch (BusinessRuleException ex) {
            model.addAttribute("cart", cart);
            model.addAttribute("pricing", cartService.calculateCartPricing(cart));
            model.addAttribute("paymentMethods", PaymentMethod.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "customer/checkout";
        }
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("orders", orderService.getCustomerOrders(user.getId()));
        return "customer/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              Model model) {
        Order order = orderService.getCustomerOrder(id, user.getId());
        model.addAttribute("order", order);
        model.addAttribute("stateHint", order.resolveState().getCustomerHint());
        return "customer/order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              RedirectAttributes redirectAttributes) {
        orderService.cancelOrderByCustomer(id, user.getId());
        redirectAttributes.addFlashAttribute("successMessage",
                "Siparişiniz iptal edildi ve ürün stokları geri yüklendi.");
        return "redirect:/orders/" + id;
    }
}
