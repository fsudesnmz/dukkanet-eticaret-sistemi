package com.klu.ecommerce.dto;

import com.klu.ecommerce.model.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CheckoutRequest {

    @NotBlank(message = "Teslimat adresi zorunludur.")
    @Size(min = 10, max = 350, message = "Lütfen en az 10 karakterlik açık bir teslimat adresi giriniz.")
    private String shippingAddress;

    @NotBlank(message = "Şehir bilgisi zorunludur.")
    @Size(min = 2, max = 80, message = "Geçerli bir şehir giriniz.")
    private String shippingCity;

    @NotNull(message = "Ödeme yöntemi seçimi zorunludur.")
    private PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;

    @Size(max = 300, message = "Sipariş notu en fazla 300 karakter olabilir.")
    private String customerNote;

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingCity() {
        return shippingCity;
    }

    public void setShippingCity(String shippingCity) {
        this.shippingCity = shippingCity;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCustomerNote() {
        return customerNote;
    }

    public void setCustomerNote(String customerNote) {
        this.customerNote = customerNote;
    }
}
