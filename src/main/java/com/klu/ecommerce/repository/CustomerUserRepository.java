package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.CustomerUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerUserRepository extends JpaRepository<CustomerUser, Long> {
    Optional<CustomerUser> findByUsernameIgnoreCase(String username);
}
