package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.ProfileUpdateRequest;
import com.klu.ecommerce.exception.BusinessRuleException;
import com.klu.ecommerce.exception.ResourceNotFoundException;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.repository.CustomerUserRepository;
import com.klu.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final CustomerUserRepository customerUserRepository;
    private final UserRepository userRepository;

    public UserService(CustomerUserRepository customerUserRepository, UserRepository userRepository) {
        this.customerUserRepository = customerUserRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CustomerUser getCustomerById(Long customerId) {
        return customerUserRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Müşteri profili bulunamadı."));
    }

    @Transactional
    public CustomerUser updateCustomerProfile(Long customerId, ProfileUpdateRequest request) {
        CustomerUser customer = getCustomerById(customerId);
        String trimmedUsername = request.getUsername().trim();
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        userRepository.findByUsernameIgnoreCase(trimmedUsername).ifPresent(existing -> {
            if (!existing.getId().equals(customer.getId())) {
                throw new BusinessRuleException("Bu kullanıcı adı başka bir kullanıcı tarafından kullanılıyor.");
            }
        });

        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(existing -> {
            if (!existing.getId().equals(customer.getId())) {
                throw new BusinessRuleException("Bu e-posta adresi başka bir kullanıcı tarafından kullanılıyor.");
            }
        });

        customer.setUsername(trimmedUsername);
        customer.updateContactInfo(request.getFullName(), request.getPhone());
        customer.setEmail(normalizedEmail);
        customer.setDefaultAddress(request.getDefaultAddress() != null ? request.getDefaultAddress().trim() : null);
        customer.setCity(request.getCity() != null ? request.getCity().trim() : null);

        return customerUserRepository.save(customer);
    }
}
