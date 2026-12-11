package com.westminster.food_delivery.model;

import java.util.ArrayList;
import java.util.List;

// Model class for a customer's food order
public class Order {

    private Long id;

    private String customerName;

    // The restaurant all items must come from
    private Long restaurantId;

    // The items the customer ordered
    private List<MenuItem> items = new ArrayList<>();

    // The delivery type for this order (polymorphism: Standard, Express or Scheduled)
    private Delivery delivery;

    // ID of the courier assigned to this order (null until one is assigned)
    private Long courierId;

    // Total of the item prices plus the delivery fee
    private double totalPrice;

    // Status of the order, for example PLACED
    private String status;

    // Empty constructor, needed so Spring can build the object from JSON
    public Order() {
    }

    public Order(Long id, String customerName, Long restaurantId, List<MenuItem> items,
                 Delivery delivery, Long courierId, double totalPrice, String status) {
        this.id = id;
        setCustomerName(customerName);
        this.restaurantId = restaurantId;
        this.items = items;
        this.delivery = delivery;
        this.courierId = courierId;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerName() { return customerName; }

    public void setCustomerName(String customerName) {
        // Customer name must not be null or empty
        if (customerName == null || customerName.isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be empty");
        }
        this.customerName = customerName;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public List<MenuItem> getItems() {
        return items;
    }
    public void setItems(List<MenuItem> items) {
        this.items = items;
    }

    public Delivery getDelivery() {
        return delivery;
    }
    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public Long getCourierId() {
        return courierId;
    }
    public void setCourierId(Long courierId) {
        this.courierId = courierId;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}