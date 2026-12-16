package com.klu.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class AdminUser extends BaseUser {

    @Column(nullable = false, length = 80)
    private String department = "Operasyon & Katalog";

    @Column(name = "employee_code", nullable = false, unique = true, length = 40)
    private String employeeCode;

    @Column(name = "access_level", nullable = false, length = 40)
    private String accessLevel = "FULL";

    public AdminUser() {
        setRole(Role.ADMIN);
    }

    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }

    @Override
    public String getRoleDisplayName() {
        return "Yönetici";
    }

    @Override
    public boolean canManageCatalog() {
        return isActive();
    }

    @Override
    public boolean canPlaceOrder() {
        return false;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }
}
