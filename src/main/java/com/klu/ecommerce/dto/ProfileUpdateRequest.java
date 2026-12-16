package com.klu.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileUpdateRequest {

    @NotBlank(message = "Kullanıcı adı boş bırakılamaz.")
    @Size(min = 3, max = 40, message = "Kullanıcı adı 3 ile 40 karakter arasında olmalıdır.")
    private String username;

    @NotBlank(message = "Ad soyad boş bırakılamaz.")
    @Size(min = 2, max = 100, message = "Ad soyad 2 ile 100 karakter arasında olmalıdır.")
    private String fullName;

    @NotBlank(message = "E-posta adresi boş bırakılamaz.")
    @Email(message = "Geçerli bir e-posta adresi giriniz.")
    private String email;

    @Size(max = 30, message = "Telefon en fazla 30 karakter olabilir.")
    private String phone;

    @Size(max = 300, message = "Teslimat adresi en fazla 300 karakter olabilir.")
    private String defaultAddress;

    @Size(max = 80, message = "Şehir en fazla 80 karakter olabilir.")
    private String city;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(String defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
