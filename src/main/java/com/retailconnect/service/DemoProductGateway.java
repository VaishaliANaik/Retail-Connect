package com.retailconnect.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class DemoProductGateway implements ProductGateway {

    private final Map<Long, ProductDetails> products =
            new ConcurrentHashMap<>();

    public DemoProductGateway() {
        // These IDs, names and prices match CustomerController's
        // temporary demonstration catalogue.
        add(1L, "Rice", "120.00", 100);
        add(2L, "Cooking Oil", "180.00", 100);
        add(3L, "Grocery Pack", "899.00", 50);
        add(4L, "Milk", "60.00", 100);

        add(5L, "Casual T-Shirt", "599.00", 50);
        add(6L, "Jeans", "1199.00", 40);
        add(7L, "Kurti", "799.00", 40);
        add(8L, "Jacket", "1499.00", 30);

        add(9L, "Wireless Headphones", "1499.00", 20);
        add(10L, "Wireless Mouse", "499.00", 40);
        add(11L, "Keyboard", "899.00", 30);
        add(12L, "Bluetooth Speaker", "1999.00", 20);
    }

    private void add(Long id, String name, String price, int stock) {
        products.put(id, new ProductDetails(
                id, name, new BigDecimal(price), stock, true));
    }

    @Override
    public ProductDetails getProduct(Long productId) {
        return products.get(productId);
    }

    @Override
    public synchronized void reduceStock(Long productId, int quantity) {

        ProductDetails product = products.get(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        if (quantity < 1 || quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName());
        }

        products.put(productId, new ProductDetails(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock() - quantity,
                product.isActive()));
    }
}
