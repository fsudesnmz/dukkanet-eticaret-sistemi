package com.klu.ecommerce.config;

import com.klu.ecommerce.model.BaseUser;
import com.klu.ecommerce.model.Role;
import com.klu.ecommerce.repository.UserRepository;
import com.klu.ecommerce.security.CustomUserDetails;
import com.klu.ecommerce.service.CartService;
import com.klu.ecommerce.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public GlobalModelAttributes(CartService cartService,
                                 NotificationService notificationService,
                                 UserRepository userRepository) {
        this.cartService = cartService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @ModelAttribute("cartItemCount")
    public int cartItemCount(@AuthenticationPrincipal CustomUserDetails user) {
        if (user != null && user.getRole() == Role.CUSTOMER) {
            return cartService.getOrCreateCart(user.getId()).getTotalItemCount();
        }
        return 0;
    }

    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount(@AuthenticationPrincipal CustomUserDetails user) {
        if (user != null && user.getRole() == Role.CUSTOMER) {
            return notificationService.getUnreadCount(user.getId());
        }
        return 0;
    }

    @ModelAttribute("currentUserFullName")
    public String currentUserFullName(@AuthenticationPrincipal CustomUserDetails user) {
        if (user == null) {
            return null;
        }
        return userRepository.findById(user.getId())
                .map(BaseUser::getFullName)
                .orElse(user.getFullName());
    }
}
