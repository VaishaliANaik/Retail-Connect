package com.retailconnect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.retailconnect.dto.AdminDashboardDTO;
import com.retailconnect.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller 
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

	private final AdminService adminService;
	
	@GetMapping("/dashboard")
	public String dashboard(Model model) {

	    AdminDashboardDTO dashboard =
	            AdminService.getDashboardData();

	    model.addAttribute("dashboard", dashboard);

	    return "admin/dashboard";
	}
	
	
}
