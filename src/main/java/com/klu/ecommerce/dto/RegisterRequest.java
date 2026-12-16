package com.klu.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Kullanıcı adı zorunludur.")
    @Size(min = 3, max = 40, message = "Kullanıcı adı 3 ile 40 karakter arasında olmalıdır.")
    private String username;

    @NotBlank(message = "E-posta adresi zorunludur.")
    @Email(message = "Geçerli bir e-posta adresi giriniz.")
    private String email;

    @NotBlank(message = "Ad soyad zorunludur.")
    @Size(min = 2, max = 100, message = "Ad soyad 2 ile 100 karakter arasında olmalıdır.")
    private String fullName;

    @Size(max = 30, message = "Telefon numarası en fazla 30 karakter olabilir.")
    private String phone;

    @Size(max = 300, message = "Adres en fazla 300 karakter olabilir.")
    private String defaultAddress;

    @Size(max = 80, message = "Şehir adı en fazla 80 karakter olabilir.")
    private String city;

    @NotBlank(message = "Şifre zorunludur.")
    @Size(min = 6, max = 64, message = "Şifre en az 6 karakter olmalıdır.")
    private String password;

    @NotBlank(message = "Şifre tekrarı zorunludur.")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
