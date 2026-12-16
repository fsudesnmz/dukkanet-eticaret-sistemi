package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.ProductForm;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.pattern.builder.ProductFilterCriteria;
import com.klu.ecommerce.service.CategoryService;
import com.klu.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {
        ProductFilterCriteria criteria = ProductFilterCriteria.builder()
                .keyword(keyword)
                .categoryId(categoryId)
                .onlyActive(false)
                .build();
        model.addAttribute("products", productService.searchProducts(criteria));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = productService.getProductById(id);
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setName(p.getName());
        form.setSku(p.getSku());
        form.setDescription(p.getDescription());
        form.setPrice(p.getPrice());
        form.setStockQuantity(p.getStockQuantity());
        form.setCategoryId(p.getCategory().getId());
        form.setImageUrl(p.getImageUrl());
        form.setActive(p.isActive());

        model.addAttribute("productForm", form);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/product-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("productForm") ProductForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/product-form";
        }
        try {
            productService.saveProduct(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    form.getId() != null ? "Ürün güncellendi." : "Yeni ürün eklendi.");
            return "redirect:/admin/products";
        } catch (BusinessRuleException ex) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/product-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggleActive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.toggleActiveStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "Ürün aktif/pasif durumu güncellendi.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/stock")
    public String updateStock(@PathVariable Long id,
                              @RequestParam int stockQuantity,
                              RedirectAttributes redirectAttributes) {
        productService.updateStock(id, stockQuantity);
        redirectAttributes.addFlashAttribute("successMessage", "Stok miktarı güncellendi.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "Ürün silindi.");
        return "redirect:/admin/products";
    }
}
