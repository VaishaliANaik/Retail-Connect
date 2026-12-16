package com.retailconnect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.retailconnect.dto.CheckoutDTO;
import com.retailconnect.dto.PlaceOrderDTO;
import com.retailconnect.service.OrderService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/customer/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Display the existing single-product order form.
    @GetMapping("/place")
    public String showPlaceOrderForm(
            @RequestParam("productId") Long productId,
            Model model) {

        PlaceOrderDTO orderDTO = new PlaceOrderDTO();
        orderDTO.setProductId(productId);

        model.addAttribute("orderDTO", orderDTO);

        return "order/place-order";
    }

    // Submit an existing single-product order.
    @PostMapping("/place")
    public String placeOrder(
            @Valid @ModelAttribute("orderDTO") PlaceOrderDTO orderDTO,
            BindingResult result,
            @RequestParam("customerId") Long customerId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "order/place-order";
        }

        try {
            orderService.placeOrder(customerId, orderDTO);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your order was placed successfully!");

            return "redirect:/customer/orders/my-orders?customerId="
                    + customerId;

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "order/place-order";
        }
    }

    // Checkout all products currently in the shopping cart.
    @PostMapping("/checkout")
    public String checkout(
            @Valid @ModelAttribute("checkout") CheckoutDTO checkout,
            BindingResult result,
            @RequestParam(defaultValue = "1") Long customerId,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please check your cart and enter a valid delivery address.");
            return "redirect:/customer/cart";
        }

        try {
            int numberOfItems = orderService
                    .placeOrders(customerId, checkout).size();

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Order placed successfully! "
                    + numberOfItems + " order item(s) were saved.");

            // The cart is cleared by the My Orders page after this
            // successful redirect. It is not cleared on a failed checkout.
            return "redirect:/customer/orders/my-orders?customerId="
                    + customerId;

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
            return "redirect:/customer/cart";
        }
    }

    // Display all orders belonging to the customer.
    @GetMapping("/my-orders")
    public String showMyOrders(
            @RequestParam(defaultValue = "1") Long customerId,
            Model model) {

        model.addAttribute(
                "orders",
                orderService.getCustomerOrders(customerId));

        return "order/my-orders";
    }

    // Display an individual order.
    @GetMapping("/{orderId}")
    public String showOrderDetails(
            @PathVariable("orderId") Long orderId,
            @RequestParam(defaultValue = "1") Long customerId,
            Model model) {

        model.addAttribute(
                "order",
                orderService.getCustomerOrder(orderId, customerId));

        return "order/order-details";
    }
}
