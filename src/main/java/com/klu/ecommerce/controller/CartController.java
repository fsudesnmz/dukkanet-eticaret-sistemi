package com.klu.ecommerce.controller;

import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Cart cart = cartService.getOrCreateCart(user.getId());
        model.addAttribute("cart", cart);
        model.addAttribute("pricing", cartService.calculateCartPricing(cart));
        return "customer/cart";
    }

    @PostMapping("/add")
    public String addToCart(@AuthenticationPrincipal CustomUserDetails user,
                            @RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        cartService.addItem(user.getId(), productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Ürün sepetinize eklendi.");
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@AuthenticationPrincipal CustomUserDetails user,
                                 @RequestParam Long productId,
                                 @RequestParam int quantity,
                                 RedirectAttributes redirectAttributes) {
        cartService.updateQuantity(user.getId(), productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Sepet miktarı güncellendi.");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeItem(@AuthenticationPrincipal CustomUserDetails user,
                             @RequestParam Long productId,
                             RedirectAttributes redirectAttributes) {
        cartService.removeItem(user.getId(), productId);
        redirectAttributes.addFlashAttribute("successMessage", "Ürün sepetten çıkarıldı.");
        return "redirect:/cart";
    }
}
