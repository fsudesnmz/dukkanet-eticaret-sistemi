package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.ReviewRequest;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.ProductService;
import com.klu.ecommerce.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;

    public ProductController(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService = reviewService;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product product = productService.getActiveProductById(id);
        model.addAttribute("product", product);
        if (!model.containsAttribute("reviewRequest")) {
            model.addAttribute("reviewRequest", new ReviewRequest());
        }
        return "products/detail";
    }

    @PostMapping("/{id}/reviews")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String addReview(@PathVariable Long id,
                            @AuthenticationPrincipal CustomUserDetails user,
                            @Valid @ModelAttribute("reviewRequest") ReviewRequest request,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/products/" + id;
        }
        reviewService.addReview(id, user.getId(), request);
        redirectAttributes.addFlashAttribute("successMessage", "Değerlendirmeniz kaydedildi.");
        return "redirect:/products/" + id;
    }
}
