package com.westminster.food_delivery.model;

// Model class for one item on a restaurant's menu
public class MenuItem {

    // Unique ID, used as the key in the repository
    private Long id;

    private String name;

    private double price;

    // ID of the restaurant this item belongs to.
    // Used later to check that all items in an order come from the same restaurant.
    private Long restaurantId;

    // Empty constructor, needed so Spring can build the object from JSON
    public MenuItem() {
    }

    // Constructor that sets every field (name and price go through the setters so they are checked)
    public MenuItem(Long id, String name, double price, Long restaurantId) {
        this.id = id;
        setName(name);
        setPrice(price);
        this.restaurantId = restaurantId;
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
            throw new IllegalArgumentException("Menu item name must not be empty");
        }
        this.name = name;
    }

    public double getPrice() { return price; }

    public void setPrice(double price) {
        // Price must not be negative
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        this.price = price;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }
    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
}