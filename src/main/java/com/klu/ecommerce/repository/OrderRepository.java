package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);
    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);
    long countByStatus(OrderStatus status);
}
