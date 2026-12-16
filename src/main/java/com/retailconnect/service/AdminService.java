
package com.retailconnect.service;

import java.util.List;

import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.entity.LoginDetailsShopkeer;

public interface AdminService {

    // Retrieve all registered users
    List<AdminUserDTO> getAllUsers();
    
    List<AdminUserDTO> getAllActiveUsers();
    
    List<AdminUserDTO> getAllIactiveUsers();

    // Retrieve dashboard statistics
    AdminDashboardDTO getDashboardData();

    public void deactivateUser(Long id);
    
    public void activateUser(Long id);
    
    public void registerAdmin(
			String fullName,
            String email,
            String phone,
            String password
            );
    
   public LoginDetailsShopkeer getShopKeeperDetail(Long id);
    
    
   }