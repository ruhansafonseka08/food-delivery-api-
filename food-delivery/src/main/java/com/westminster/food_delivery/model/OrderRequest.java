package com.westminster.food_delivery.model;

import java.time.LocalDateTime;
import java.util.List;

// The data a customer sends to place an order
public class OrderRequest {

    private String customerName;
    private Long restaurantId;

    // IDs of the menu items being ordered
    private List<Long> menuItemIds;

    // STANDARD, EXPRESS or SCHEDULED
    private String deliveryType;

    // Distance from the restaurant to the customer in km
    private double distanceKm;

    // Only needed for SCHEDULED delivery
    private LocalDateTime scheduledTime;

    // Optional: ask for a specific courier; if empty, the first available one is used
    private Long courierId;

    public OrderRequest() {
    }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public List<Long> getMenuItemIds() { return menuItemIds; }
    public void setMenuItemIds(List<Long> menuItemIds) { this.menuItemIds = menuItemIds; }

    public String getDeliveryType() { return deliveryType; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public Long getCourierId() { return courierId; }
    public void setCourierId(Long courierId) { this.courierId = courierId; }
}