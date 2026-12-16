package com.klu.ecommerce.controller;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;
import com.klu.ecommerce.pattern.builder.OrderFilterCriteria;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.OrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String customerQuery,
                       @RequestParam(required = false) OrderStatus status,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                       Model model) {
        try {
            OrderFilterCriteria criteria = OrderFilterCriteria.builder()
                    .customerQuery(customerQuery)
                    .status(status)
                    .startDate(startDate)
                    .endDate(endDate)
                    .build();
            model.addAttribute("orders", orderService.searchOrdersForAdmin(criteria));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("orders", orderService.searchOrdersForAdmin(
                    OrderFilterCriteria.builder().build()));
        }

        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("customerQuery", customerQuery);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("allowedNextStatuses", order.getAllowedNextStatuses());
        return "admin/order-detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus targetStatus,
                               @AuthenticationPrincipal CustomUserDetails admin,
                               RedirectAttributes redirectAttributes) {
        Order updated = orderService.updateOrderStatusByAdmin(id, targetStatus, admin.getUsername());
        redirectAttributes.addFlashAttribute("successMessage",
                "Sipariş durumu '" + updated.getStatus().getDisplayName() + "' olarak güncellendi.");
        return "redirect:/admin/orders/" + id;
    }
}
