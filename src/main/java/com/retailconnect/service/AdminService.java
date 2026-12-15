
package com.retailconnect.service;

import java.util.List;

import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.dto.AdminDashboardDTO;

public interface AdminService {

    // Retrieve all registered users
    List<AdminUserDTO> getAllUsers();

    // Retrieve dashboard statistics
    AdminDashboardDTO getDashboardData();

}
