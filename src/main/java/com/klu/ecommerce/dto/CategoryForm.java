package com.klu.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryForm {

    private Long id;

    @NotBlank(message = "Kategori adı zorunludur.")
    @Size(min = 2, max = 80, message = "Kategori adı 2 ile 80 karakter arasında olmalıdır.")
    private String name;

    @Size(max = 300, message = "Açıklama en fazla 300 karakter olabilir.")
    private String description;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
