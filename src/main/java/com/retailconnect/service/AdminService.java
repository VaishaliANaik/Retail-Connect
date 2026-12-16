
package com.retailconnect.service;

import java.util.List;

import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.entity.LoginDetailsShopkeer;

public interface AdminService {

    List<AdminUserDTO> getAllUsers();

    List<AdminUserDTO> getAllActiveUsers();

    List<AdminUserDTO> getAllIactiveUsers();

    AdminDashboardDTO getDashboardData();

    void deactivateUser(Long id);

    void activateUser(Long id);

    void registerAdmin(
            String fullName,
            String email,
            String phone,
            String password
    );

    // Shopkeeper management
    List<LoginDetailsShopkeer> getPendingShopkeepers();

    List<LoginDetailsShopkeer> getAllShopkeepers();

    LoginDetailsShopkeer getShopkeeperById(Long id);

    void approveShopkeeper(Long id);

    void rejectShopkeeper(Long id, String verificationMessage);
}
