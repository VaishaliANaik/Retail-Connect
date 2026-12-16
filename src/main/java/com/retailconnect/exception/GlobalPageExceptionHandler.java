package com.retailconnect.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.retailconnect.entity.LoginDetails;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalPageExceptionHandler {

    // Duplicate Resource
    @ExceptionHandler(DuplicateResourceException.class)
    public String handleDuplicateResource(
            DuplicateResourceException ex, Model model,
            HttpServletRequest request) {

        model.addAttribute("errorMessage", ex.getMessage());

        String uri = request.getRequestURI();

        if (uri.startsWith("/users/customer/register")) {
            return "auth/register";
        }

        if (uri.startsWith("/users/shopkeeper/register")) {
            return "auth/shopkeeper-register";
        }

        if (uri.startsWith("/admin/create")) {
        	model.addAttribute("adminDTO", new LoginDetails());
            return "admin/create-admin";
        }
        
        return "auth/login";
    }
    

    // Resource Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(
            ResourceNotFoundException ex, Model model) {

        model.addAttribute("errorMessage", ex.getMessage());

        return "error/404";
    }

    // General Exception
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(
            Exception ex, Model model) {

        model.addAttribute(
                "errorMessage",
                "Something went wrong. Please try again later."
        );

        return "error/500";
    }
}