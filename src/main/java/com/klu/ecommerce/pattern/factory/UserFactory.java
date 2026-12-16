package com.klu.ecommerce.pattern.factory;

import com.klu.ecommerce.model.AdminUser;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Role;
import org.springframework.stereotype.Component;

/**
 * Tasarım Deseni #2 (Ek Fabrika): UserFactory
 * BaseUser hiyerarşisindeki somut kullanıcı nesnelerinin (CustomerUser / AdminUser)
 * varsayılan rol ve alanlarıyla tutarlı oluşturulmasını sağlar.
 */
@Component
public class UserFactory {

    public CustomerUser createCustomer(String username,
                                       String email,
                                       String encodedPassword,
                                       String fullName,
                                       String phone,
                                       String defaultAddress,
                                       String city) {
        CustomerUser customer = new CustomerUser();
        customer.setUsername(username.trim());
        customer.setEmail(email.trim().toLowerCase());
        customer.setPasswordHash(encodedPassword);
        customer.setFullName(fullName.trim());
        customer.setPhone(phone != null ? phone.trim() : null);
        customer.setDefaultAddress(defaultAddress != null ? defaultAddress.trim() : null);
        customer.setCity(city != null ? city.trim() : null);
        customer.setRole(Role.CUSTOMER);
        customer.setActive(true);
        return customer;
    }

    public AdminUser createAdmin(String username,
                                 String email,
                                 String encodedPassword,
                                 String fullName,
                                 String phone,
                                 String department,
                                 String employeeCode) {
        AdminUser admin = new AdminUser();
        admin.setUsername(username.trim());
        admin.setEmail(email.trim().toLowerCase());
        admin.setPasswordHash(encodedPassword);
        admin.setFullName(fullName.trim());
        admin.setPhone(phone != null ? phone.trim() : null);
        admin.setDepartment(department);
        admin.setEmployeeCode(employeeCode);
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        return admin;
    }
}
