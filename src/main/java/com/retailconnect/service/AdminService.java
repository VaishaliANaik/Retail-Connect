
package com.retailconnect.service;

import java.util.List;

import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.enums.Role;
import com.retailconnect.dto.AdminDashboardDTO;

public interface AdminService {

    // Retrieve all registered users
    List<AdminUserDTO> getAllUsers();
    
    List<AdminUserDTO> getAllActiveUsers();
    
    List<AdminUserDTO> getAllIactiveUsers();

    // Retrieve dashboard statistics
    AdminDashboardDTO getDashboardData();

    public void deactivateUser(Long id);
    
    public void activateUser(Long id);
    
    
    public void registerCustomer(
			String fullName,
            String email,
            String phone,
            String password
            );
    
    
   }