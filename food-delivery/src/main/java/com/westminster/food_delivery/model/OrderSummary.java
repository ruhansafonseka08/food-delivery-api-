package com.westminster.food_delivery.model;

import java.util.Map;

// Summary of all orders: how many, how much money, and how many per status
public class OrderSummary {

    private int totalOrders;
    private double totalRevenue;
    private double averageOrderValue;

    // For example {"DELIVERED": 4, "ON_DELIVERY": 1}
    private Map<String, Long> ordersByStatus;

    public OrderSummary() {
    }

    public OrderSummary(int totalOrders, double totalRevenue, double averageOrderValue,
                        Map<String, Long> ordersByStatus) {
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.averageOrderValue = averageOrderValue;
        this.ordersByStatus = ordersByStatus;
    }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(double averageOrderValue) { this.averageOrderValue = averageOrderValue; }

    public Map<String, Long> getOrdersByStatus() { return ordersByStatus; }
    public void setOrdersByStatus(Map<String, Long> ordersByStatus) { this.ordersByStatus = ordersByStatus; }
}