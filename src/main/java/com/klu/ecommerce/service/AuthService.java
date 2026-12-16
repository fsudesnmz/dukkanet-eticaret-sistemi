package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.RegisterRequest;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.model.Cart;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.pattern.factory.UserFactory;
import com.klu.ecommerce.repository.CartRepository;
import com.klu.ecommerce.repository.CustomerUserRepository;
import com.klu.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerUserRepository customerUserRepository;
    private final CartRepository cartRepository;
    private final UserFactory userFactory;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       CustomerUserRepository customerUserRepository,
                       CartRepository cartRepository,
                       UserFactory userFactory,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerUserRepository = customerUserRepository;
        this.cartRepository = cartRepository;
        this.userFactory = userFactory;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerUser registerCustomer(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessRuleException("Şifre ve şifre tekrarı birbiriyle eşleşmiyor.");
        }
        if (userRepository.existsByUsernameIgnoreCase(request.getUsername().trim())) {
            throw new BusinessRuleException("Bu kullanıcı adı zaten kullanılıyor.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {
            throw new BusinessRuleException("Bu e-posta adresi ile daha önce kayıt olunmuş.");
        }

        CustomerUser customer = userFactory.createCustomer(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getPhone(),
                request.getDefaultAddress(),
                request.getCity()
        );
        CustomerUser saved = customerUserRepository.save(customer);

        Cart cart = new Cart();
        cart.setCustomer(saved);
        cartRepository.save(cart);

        return saved;
    }
}
