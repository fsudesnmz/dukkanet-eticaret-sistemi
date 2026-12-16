package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.SystemRuleUpdateRequest;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.pattern.observer.OrderEventPublisher;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.repository.CategoryRepository;
import com.klu.ecommerce.repository.OrderEventLogRepository;
import com.klu.ecommerce.repository.OrderRepository;
import com.klu.ecommerce.repository.ProductRepository;
import com.klu.ecommerce.service.SystemRulePersistenceService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final OrderEventLogRepository orderEventLogRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final SystemRulePersistenceService systemRulePersistenceService;

    public AdminDashboardController(ProductRepository productRepository,
                                    CategoryRepository categoryRepository,
                                    OrderRepository orderRepository,
                                    OrderEventLogRepository orderEventLogRepository,
                                    OrderEventPublisher orderEventPublisher,
                                    SystemRulePersistenceService systemRulePersistenceService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.orderEventLogRepository = orderEventLogRepository;
        this.orderEventPublisher = orderEventPublisher;
        this.systemRulePersistenceService = systemRulePersistenceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        SystemRuleManager rules = SystemRuleManager.getInstance();
        SystemRuleUpdateRequest ruleForm = new SystemRuleUpdateRequest();
        ruleForm.setFreeShippingThreshold(rules.getFreeShippingThreshold());
        ruleForm.setStandardShippingFee(rules.getStandardShippingFee());
        ruleForm.setVipDiscountRate(rules.getVipDiscountRate());
        ruleForm.setLowStockThreshold(rules.getLowStockThreshold());
        ruleForm.setMaxQuantityPerItem(rules.getMaxQuantityPerItem());

        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("pendingOrders", orderRepository.countByStatus(OrderStatus.CREATED));
        model.addAttribute("lowStockProducts",
                productRepository.findByStockQuantityLessThanEqualOrderByStockQuantityAsc(rules.getLowStockThreshold()));
        model.addAttribute("observerCount", orderEventPublisher.getObserverCount());
        model.addAttribute("ruleForm", ruleForm);
        return "admin/dashboard";
    }

    @PostMapping("/rules")
    public String updateRules(@Valid @ModelAttribute("ruleForm") SystemRuleUpdateRequest form,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/dashboard";
        }
        try {
            systemRulePersistenceService.updateAndPersistRules(
                    form.getFreeShippingThreshold(),
                    form.getStandardShippingFee(),
                    form.getVipDiscountRate(),
                    form.getLowStockThreshold(),
                    form.getMaxQuantityPerItem()
            );
            redirectAttributes.addFlashAttribute("successMessage",
                    "Singleton SystemRuleManager kuralları güncellendi ve veritabanına kaydedildi.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/logs")
    public String eventLogs(Model model) {
        model.addAttribute("logs", orderEventLogRepository.findTop50ByOrderByCreatedAtDesc());
        return "admin/logs";
    }
}
