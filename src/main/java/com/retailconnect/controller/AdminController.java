package com.retailconnect.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.retailconnect.dto.AdminUserDTO;
import com.retailconnect.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller 
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

	private final AdminService adminService;
	
//	@GetMapping("/dashboard")
//	public String dashboard(Model model) {
//
//	    AdminDashboardDTO dashboard =
//	            adminService.getDashboardData();
//
//	    model.addAttribute("dashboard", dashboard);
//
//	    return "admin/dashboard";
//	}
	
	
	@GetMapping("/users")
	public String getUsers(Model model) {

	   List<AdminUserDTO> dashboard =
	            adminService.getAllUsers();

	    model.addAttribute("users", dashboard);

	    return "admin/users";
	}
	
	
	
	
}
