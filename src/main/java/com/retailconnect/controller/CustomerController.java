package com.retailconnect.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "customer/dashboard";
    }

    @GetMapping("/shops")
    public String showShops() {
        return "customer/shop-list";
    }

    @GetMapping("/products")
    public String showProducts(
            @RequestParam(required = false) Long shopId,
            Model model) {

        List<ProductViewDTO> products = getProductsByShop(shopId);

        model.addAttribute("products", products);
        model.addAttribute("shopId", shopId);
        model.addAttribute("shopName",
                shopId == null ? "All Shops" : getShopName(shopId));

        return "customer/product-list";
    }

    private String getShopName(Long shopId) {
        if (shopId == null) {
            return "All Shops";
        }

        return switch (shopId.intValue()) {
            case 1 -> "Fresh Mart";
            case 2 -> "Fashion Hub";
            case 3 -> "Electro World";
            default -> "Unknown Shop";
        };
    }

    /*
     * Temporary demonstration catalogue.
     * Replace this method with Member 3's product service
     * when the Product Management module is integrated.
     */
    private List<ProductViewDTO> getProductsByShop(Long shopId) {

        List<ProductViewDTO> allProducts = new ArrayList<>();

        allProducts.addAll(List.of(
            new ProductViewDTO(1L, 1L, "Rice",
                    "Premium quality rice", new BigDecimal("120.00")),
            new ProductViewDTO(2L, 1L, "Cooking Oil",
                    "Healthy cooking oil", new BigDecimal("180.00")),
            new ProductViewDTO(3L, 1L, "Grocery Pack",
                    "Daily grocery essentials", new BigDecimal("899.00")),
            new ProductViewDTO(4L, 1L, "Milk",
                    "Fresh dairy milk", new BigDecimal("60.00"))
        ));

        allProducts.addAll(List.of(
            new ProductViewDTO(5L, 2L, "Casual T-Shirt",
                    "Comfortable cotton T-shirt", new BigDecimal("599.00")),
            new ProductViewDTO(6L, 2L, "Jeans",
                    "Stylish denim jeans", new BigDecimal("1199.00")),
            new ProductViewDTO(7L, 2L, "Kurti",
                    "Traditional fashion wear", new BigDecimal("799.00")),
            new ProductViewDTO(8L, 2L, "Jacket",
                    "Trendy casual jacket", new BigDecimal("1499.00"))
        ));

        allProducts.addAll(List.of(
            new ProductViewDTO(9L, 3L, "Wireless Headphones",
                    "High quality wireless headphones", new BigDecimal("1499.00")),
            new ProductViewDTO(10L, 3L, "Wireless Mouse",
                    "Ergonomic computer mouse", new BigDecimal("499.00")),
            new ProductViewDTO(11L, 3L, "Keyboard",
                    "USB computer keyboard", new BigDecimal("899.00")),
            new ProductViewDTO(12L, 3L, "Bluetooth Speaker",
                    "Portable Bluetooth speaker", new BigDecimal("1999.00"))
        ));

        if (shopId == null) {
            return allProducts;
        }

        return allProducts.stream()
                .filter(product -> product.getShopId().equals(shopId))
                .toList();
    }

    @GetMapping("/cart")
    public String showCart() {
        return "customer/cart";
    }

    public static class ProductViewDTO {

        private final Long id;
        private final Long shopId;
        private final String name;
        private final String description;
        private final BigDecimal price;

        public ProductViewDTO(Long id, Long shopId, String name,
                String description, BigDecimal price) {
            this.id = id;
            this.shopId = shopId;
            this.name = name;
            this.description = description;
            this.price = price;
        }

        public Long getId() {
            return id;
        }

        public Long getShopId() {
            return shopId;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public BigDecimal getPrice() {
            return price;
        }
    }
}
