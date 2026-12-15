package com.retailconnect.controller;

import java.io.IOException;
import java.time.LocalTime;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.retailconnect.entity.LoginDetails;
import com.retailconnect.entity.LoginDetailsShopkeer;
import com.retailconnect.enums.Role;
import com.retailconnect.enums.VerificationStatus;
import com.retailconnect.service.UserService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller  // Mandatory
@RequestMapping("/users")

@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@GetMapping("/login")
	public String renderLoginPage(Model map) {
		System.out.println("In render List "+map);
     
		map.addAttribute("server_time", LocalTime.now());
		return "auth/login"; 		
	}
	
	@PostMapping("/login")
	public String renderLogin(
			@RequestParam("email") String email,
	        @RequestParam("password") String pass,
	        HttpSession session,
	        Model model){
		
		System.out.println("In render List ");
		Optional<LoginDetails> result = userService.getUsersByEmail(email);

		if (result.isEmpty()) {
            model.addAttribute("error", "Invalid email or password");
            return "auth/login";
        }
		
		LoginDetails user= result.get();
		
		if(!pass.equals(user.getPassword())) {
			model.addAttribute("error", "Invalid email or password");
            return "auth/login";            
		}
		
		 session.setAttribute("loggedInUser", user);
		 
		 switch (user.getRole()) {

         case ADMIN:
             return "redirect:/admin/dashboard";

         case SHOPKEEPER:;
        	 
        	 LoginDetailsShopkeer shop = user.getShopKeeper();
             if(VerificationStatus.APPROVED==shop.getStatus()) {
            	 return "redirect:/shopkeeper/home";
             }
             if(VerificationStatus.PENDING==shop.getStatus()) {
            	 model.addAttribute("error", "Status Is Pending");
             } else{
            	 model.addAttribute("error", "Status Is Rejected");
             }
             return "auth/login";

         case CUSTOMER:
             return "redirect:/customer/home";

         default:
             model.addAttribute("error", "Invalid user role");
             return "auth/login";
        }
		 
	}
	
	
	
	@GetMapping("/register")
	public String renderRegisterPage(Model map) {
		System.out.println("In render List "+map);    
		map.addAttribute("server_time", LocalTime.now());
		return "auth/register"; 
	}
	
	@PostMapping("/register")
	public String renderRegister(
			    @RequestParam String fullName,
		        @RequestParam String email,
		        @RequestParam String phone,
		        @RequestParam String password, 
		        @RequestParam Role role,
		        RedirectAttributes redirectAttributes
	        ){			
		userService.registerCustomer(
                fullName, email, phone, password, role
        );
		
		
		redirectAttributes.addFlashAttribute(
		        "success", "Registration successful! Please login."
		    );
		
		return "redirect:/users/login";
	}
	
	
	
	
	
		
	@GetMapping("/shopkeeper/register")
	public String renderRegisterAsShopPage(Model map) {
		System.out.println("In render List resioter "+map);
     
		map.addAttribute("server_time", LocalTime.now());
		return "auth/shopkeeper-register";	
	}
	
	
		
	@PostMapping("/shopkeeper/register")
	public String renderRegisterAsShop(
			    @RequestParam String fullName,
		        @RequestParam String email,
		        @RequestParam String phone,
		        @RequestParam String password, 
		        @RequestParam String shopName,
		        @RequestParam("shopImage") MultipartFile shopImage,
		        @RequestParam Role role,
		        RedirectAttributes redirectAttributes
	        ) throws IOException {
		
		userService.registerShopkeeper(
                fullName, email, phone, password, role, shopName, shopImage
        ) ;
		
		redirectAttributes.addFlashAttribute(
		        "success", "Registration successful! Admin Will Verify."
		    );
		
		return "redirect:/users/login";
	}
	
}
