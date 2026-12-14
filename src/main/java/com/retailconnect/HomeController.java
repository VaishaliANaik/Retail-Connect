package com.retailconnect;

import java.time.LocalTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	public HomeController() {
		
	}
	
	@GetMapping("/")
	public String renderHomePage(Model map) {
		System.out.println("in ctor of "+getClass());
		System.out.println("in render home page");
		map.addAttribute("server_time", LocalTime.now());
		
		return "home/home";
	}
}
