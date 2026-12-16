package com.klu.ecommerce.controller;

import com.klu.ecommerce.dto.ProfileUpdateRequest;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.NotificationService;
import com.klu.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;
    private final NotificationService notificationService;

    public ProfileController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        CustomerUser customer = userService.getCustomerById(user.getId());
        ProfileUpdateRequest form = new ProfileUpdateRequest();
        form.setUsername(customer.getUsername());
        form.setFullName(customer.getFullName());
        form.setEmail(customer.getEmail());
        form.setPhone(customer.getPhone());
        form.setDefaultAddress(customer.getDefaultAddress());
        form.setCity(customer.getCity());

        model.addAttribute("customer", customer);
        model.addAttribute("profileForm", form);
        return "customer/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails user,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateRequest form,
                                BindingResult bindingResult,
                                HttpServletRequest request,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customer", userService.getCustomerById(user.getId()));
            return "customer/profile";
        }
        try {
            CustomerUser updated = userService.updateCustomerProfile(user.getId(), form);
            refreshAuthentication(updated, request);
            redirectAttributes.addFlashAttribute("successMessage", "Profil bilgileriniz güncellendi.");
            return "redirect:/profile";
        } catch (BusinessRuleException ex) {
            model.addAttribute("customer", userService.getCustomerById(user.getId()));
            model.addAttribute("errorMessage", ex.getMessage());
            return "customer/profile";
        }
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("notifications", notificationService.getUserNotifications(user.getId()));
        return "customer/notifications";
    }

    @GetMapping("/notifications/{id}/open")
    public String openNotification(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails user) {
        var notification = notificationService.markAsReadAndGet(id, user.getId());
        if (notification.getOrderId() != null) {
            return "redirect:/orders/" + notification.getOrderId();
        }
        return "redirect:/notifications";
    }

    private void refreshAuthentication(CustomerUser updatedUser, HttpServletRequest request) {
        CustomUserDetails newDetails = new CustomUserDetails(updatedUser);
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        Object credentials = currentAuth != null ? currentAuth.getCredentials() : null;
        UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                newDetails, credentials, newDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(newAuth);
        SecurityContextHolder.setContext(context);
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        }
    }

    @PostMapping("/notifications/mark-read")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails user,
                              RedirectAttributes redirectAttributes) {
        notificationService.markAllAsRead(user.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Tüm bildirimler okundu olarak işaretlendi.");
        return "redirect:/notifications";
    }
}
