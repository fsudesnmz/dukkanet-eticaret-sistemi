package com.klu.ecommerce.pattern.builder;

import com.klu.ecommerce.model.OrderStatus;

import java.time.LocalDate;

/**
 * Tasarım Deseni #6: BUILDER
 * Yönetici sipariş listeleme ekranında müşteri, tarih aralığı ve sipariş durumu
 * filtrelerini esnek biçimde birleştiren sorgu nesnesi üretir.
 */
public final class OrderFilterCriteria {

    private final String customerQuery;
    private final OrderStatus status;
    private final LocalDate startDate;
    private final LocalDate endDate;

    private OrderFilterCriteria(Builder builder) {
        this.customerQuery = builder.customerQuery;
        this.status = builder.status;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCustomerQuery() {
        return customerQuery;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public static final class Builder {
        private String customerQuery;
        private OrderStatus status;
        private LocalDate startDate;
        private LocalDate endDate;

        public Builder customerQuery(String customerQuery) {
            this.customerQuery = (customerQuery != null && !customerQuery.isBlank())
                    ? customerQuery.trim()
                    : null;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder endDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public OrderFilterCriteria build() {
            if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
                throw new IllegalArgumentException("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
            }
            return new OrderFilterCriteria(this);
        }
    }
}
