package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.CategoryForm;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.model.Category;
import com.klu.ecommerce.service.CategoryService;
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
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        CategoryForm form = new CategoryForm();
        if (editId != null) {
            Category cat = categoryService.getCategoryById(editId);
            form.setId(cat.getId());
            form.setName(cat.getName());
            form.setDescription(cat.getDescription());
            form.setActive(cat.isActive());
        }
        model.addAttribute("categories", categoryService.getAllCategories());
        if (!model.containsAttribute("categoryForm")) {
            model.addAttribute("categoryForm", form);
        }
        return "admin/categories";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "admin/categories";
        }
        try {
            categoryService.saveCategory(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    form.getId() != null ? "Kategori güncellendi." : "Yeni kategori eklendi.");
            return "redirect:/admin/categories";
        } catch (BusinessRuleException ex) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/categories";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.deleteCategory(id);
        redirectAttributes.addFlashAttribute("successMessage", "Kategori silindi.");
        return "redirect:/admin/categories";
    }
}
