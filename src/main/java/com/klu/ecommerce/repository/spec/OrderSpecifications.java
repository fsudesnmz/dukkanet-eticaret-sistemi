package com.klu.ecommerce.repository.spec;

import com.klu.ecommerce.model.Order;
import com.klu.ecommerce.pattern.builder.OrderFilterCriteria;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> fromCriteria(OrderFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            var customerJoin = root.join("customer", JoinType.INNER);

            if (criteria.getCustomerQuery() != null) {
                String pattern = "%" + criteria.getCustomerQuery().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(customerJoin.get("fullName")), pattern),
                        cb.like(cb.lower(customerJoin.get("username")), pattern),
                        cb.like(cb.lower(customerJoin.get("email")), pattern),
                        cb.like(cb.lower(root.get("orderNumber")), pattern)
                ));
            }
            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }
            if (criteria.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("orderDate"), criteria.getStartDate().atStartOfDay()));
            }
            if (criteria.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("orderDate"), criteria.getEndDate().atTime(LocalTime.MAX)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
