package com.westminster.food_delivery.model;

// Model class for a restaurant (encapsulation: all fields are private)
public class Restaurant {

    // Unique ID, used as the key in the repository
    private Long id;

    private String name;

    private String address;

    // Location, used later to calculate the distance-based delivery fee (Variant A)
    private double latitude;
    private double longitude;

    // Empty constructor, needed so Spring can build the object from JSON
    public Restaurant() {
    }

    // Constructor that sets every field (name goes through the setter so it is checked)
    public Restaurant(Long id, String name, String address, double latitude, double longitude) {
        this.id = id;
        setName(name);
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and setters give controlled access to the private fields
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        // Name must not be null or empty
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Restaurant name must not be empty");
        }
        this.name = name;
    }

    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}