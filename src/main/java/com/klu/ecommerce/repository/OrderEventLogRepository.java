package com.klu.ecommerce.repository;

import com.klu.ecommerce.model.OrderEventLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderEventLogRepository extends JpaRepository<OrderEventLog, Long> {
    List<OrderEventLog> findTop50ByOrderByCreatedAtDesc();
    List<OrderEventLog> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}
