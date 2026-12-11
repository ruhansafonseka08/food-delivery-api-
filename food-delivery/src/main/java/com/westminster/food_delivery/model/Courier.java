package com.westminster.food_delivery.model;

// Model class for a delivery courier
public class Courier {

    private Long id;

    private String name;

    // false while the courier is already on a delivery (a busy courier cannot be assigned)
    private boolean available;

    // Empty constructor, needed so Spring can build the object from JSON
    public Courier() {
    }

    public Courier(Long id, String name, boolean available) {
        this.id = id;
        setName(name);
        this.available = available;
    }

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
            throw new IllegalArgumentException("Courier name must not be empty");
        }
        this.name = name;
    }

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
}