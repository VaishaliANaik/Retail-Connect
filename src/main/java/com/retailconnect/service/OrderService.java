package com.retailconnect.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.retailconnect.dto.CheckoutDTO;
import com.retailconnect.dto.PlaceOrderDTO;
import com.retailconnect.entity.CustomerOrder;
import com.retailconnect.enums.OrderStatus;
import com.retailconnect.repository.CustomerOrderRepository;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ProductGateway productGateway;

    public OrderService(CustomerOrderRepository orderRepository,
            ProductGateway productGateway) {
        this.orderRepository = orderRepository;
        this.productGateway = productGateway;
    }

    @Transactional
    public CustomerOrder placeOrder(Long customerId, PlaceOrderDTO request) {

        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        ProductGateway.ProductDetails product =
                productGateway.getProduct(request.getProductId());

        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        validateProductAndQuantity(product, request.getQuantity());

        if (request.getDeliveryAddress() == null
                || request.getDeliveryAddress().isBlank()) {
            throw new IllegalArgumentException("Delivery address is required");
        }

        BigDecimal totalPrice = product.getPrice().multiply(
                BigDecimal.valueOf(request.getQuantity()));

        CustomerOrder order = createOrder(
                customerId, product, request.getQuantity(),
                totalPrice, request.getDeliveryAddress());

        productGateway.reduceStock(product.getId(), request.getQuantity());

        return orderRepository.save(order);
    }

    /*
     * A CustomerOrder row represents one product line.
     * Therefore a multi-product cart creates one order row per cart item.
     */
    @Transactional
    public List<CustomerOrder> placeOrders(
            Long customerId, CheckoutDTO checkout) {

        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        if (checkout == null
                || checkout.getItems() == null
                || checkout.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }

        if (checkout.getDeliveryAddress() == null
                || checkout.getDeliveryAddress().isBlank()) {
            throw new IllegalArgumentException("Delivery address is required");
        }

        // Validate every item before changing stock or saving any order.
        List<ProductGateway.ProductDetails> products = new ArrayList<>();

        for (CheckoutDTO.CheckoutItemDTO item : checkout.getItems()) {

            if (item.getProductId() == null) {
                throw new IllegalArgumentException("Product ID is required");
            }

            ProductGateway.ProductDetails product =
                    productGateway.getProduct(item.getProductId());

            if (product == null) {
                throw new IllegalArgumentException(
                        "Product not found: " + item.getProductId());
            }

            validateProductAndQuantity(product, item.getQuantity());
            products.add(product);
        }

        // Reduce stock only after all cart lines have passed validation.
        for (int i = 0; i < checkout.getItems().size(); i++) {
            CheckoutDTO.CheckoutItemDTO item = checkout.getItems().get(i);
            ProductGateway.ProductDetails product = products.get(i);
            productGateway.reduceStock(product.getId(), item.getQuantity());
        }

        // Create one database order row for each cart item.
        List<CustomerOrder> orders = new ArrayList<>();

        for (int i = 0; i < checkout.getItems().size(); i++) {

            CheckoutDTO.CheckoutItemDTO item = checkout.getItems().get(i);
            ProductGateway.ProductDetails product = products.get(i);

            BigDecimal totalPrice = product.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity()));

            orders.add(createOrder(
                    customerId,
                    product,
                    item.getQuantity(),
                    totalPrice,
                    checkout.getDeliveryAddress()));
        }

        return orderRepository.saveAll(orders);
    }

    private void validateProductAndQuantity(
            ProductGateway.ProductDetails product, Integer quantity) {

        if (!product.isActive()) {
            throw new IllegalArgumentException(
                    product.getName() + " is not available");
        }

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        if (product.getStock() == null || quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName());
        }

        if (product.getPrice() == null
                || product.getPrice().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid price for " + product.getName());
        }
    }

    private CustomerOrder createOrder(
            Long customerId,
            ProductGateway.ProductDetails product,
            Integer quantity,
            BigDecimal totalPrice,
            String deliveryAddress) {

        CustomerOrder order = new CustomerOrder();

        order.setCustomerId(customerId);
        order.setProductId(product.getId());
        order.setQuantity(quantity);
        order.setUnitPrice(product.getPrice());
        order.setTotalPrice(totalPrice);
        order.setStatus(OrderStatus.PLACED);
        order.setDeliveryAddress(deliveryAddress);

        return order;
    }

    public List<CustomerOrder> getCustomerOrders(Long customerId) {

        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public CustomerOrder getCustomerOrder(Long orderId, Long customerId) {

        return orderRepository
                .findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));
    }
}
