package com.westminster.food_delivery.model;

// Abstract parent class: cannot be created directly, only through its subclasses
public abstract class Delivery {

    private Long id;

    // Distance from restaurant to customer in km (used later by the Variant A distance fee)
    private double distanceKm;

    public Delivery() {
    }

    public Delivery(Long id, double distanceKm) {
        this.id = id;
        setDistanceKm(distanceKm);
    }

    // Each subclass must provide its own fee (polymorphism)
    public abstract double calculateFee();

    // Each subclass says what type it is
    public abstract String getDeliveryType();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public double getDistanceKm() { return distanceKm; }

    public void setDistanceKm(double distanceKm) {
        // Distance must not be negative
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distance must not be negative");
        }
        this.distanceKm = distanceKm;
    }
}