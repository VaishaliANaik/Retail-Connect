package com.retailconnect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.retailconnect.entity.LoginDetails;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomePageController {

//    @GetMapping("/admin/dashboard")
//    public String adminHome(HttpSession session,Model model) {
//    	LoginDetails user = (LoginDetails) session.getAttribute("loggedInUser");
//    	if (user == null) {
//            return "redirect:/login";
//        }
//        model.addAttribute("username", user.getFullName());
//        return "admin/dashboard";
//    }
    

    @GetMapping("/shopkeeper/home")
    public String shopkeeperHome(HttpSession session,Model model) {
    	LoginDetails user = (LoginDetails) session.getAttribute("loggedInUser");
    	if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("username", user.getFullName());
        return "shop/shopkeeper-home";
    }

    @GetMapping("/customer/home")
    public String customerHome(HttpSession session,Model model) {
    	LoginDetails user = (LoginDetails) session.getAttribute("loggedInUser");
    	if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("username", user.getFullName());
        return "customer/customer-home";
    }
}
