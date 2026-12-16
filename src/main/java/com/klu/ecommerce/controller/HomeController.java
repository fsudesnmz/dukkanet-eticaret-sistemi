package com.klu.ecommerce.controller;

import com.klu.ecommerce.pattern.builder.ProductFilterCriteria;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.service.CategoryService;
import com.klu.ecommerce.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public HomeController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) BigDecimal minPrice,
                       @RequestParam(required = false) BigDecimal maxPrice,
                       Model model) {
        try {
            ProductFilterCriteria criteria = ProductFilterCriteria.builder()
                    .keyword(keyword)
                    .categoryId(categoryId)
                    .minPrice(minPrice)
                    .maxPrice(maxPrice)
                    .onlyActive(true)
                    .build();
            model.addAttribute("products", productService.searchProducts(criteria));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("products", productService.searchProducts(
                    ProductFilterCriteria.builder().onlyActive(true).build()));
        }

        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("freeShippingThreshold", SystemRuleManager.getInstance().getFreeShippingThreshold());
        return "index";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("statusCode", 403);
        model.addAttribute("errorTitle", "Erişim Yetkisi Yok");
        model.addAttribute("errorMessage", "Bu ekran yalnızca yetkili kullanıcı rolüne açıktır.");
        return "error/error";
    }
}
