
package com.retailconnect.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // Display Admin Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        AdminDashboardDTO dashboard = adminService.getDashboardData();

        model.addAttribute("totalUsers", dashboard.getTotalUsers());
        model.addAttribute("activeUsers", dashboard.getActiveUsers());
        model.addAttribute("inactiveUsers", dashboard.getInactiveUsers());
        model.addAttribute("pendingShopkeepers", dashboard.getPendingShopkeepers());

        return "admin/dashboard";
    }

    // Display all registered users
    @GetMapping("/users")
    public String getUsers(Model model) {

        List<AdminUserDTO> users = adminService.getAllUsers();

        model.addAttribute("users", users);

        return "admin/users";
    }

}
