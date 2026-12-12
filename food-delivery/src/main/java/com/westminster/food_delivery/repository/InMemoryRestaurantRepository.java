package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.Restaurant;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// In-memory implementation: data is kept in a Map and lost when the app stops
@Repository
public class InMemoryRestaurantRepository implements RestaurantRepository {

    // Stores restaurants by ID
    private final Map<Long, Restaurant> restaurants = new HashMap<>();

    // Next ID to give to a new restaurant
    private long nextId = 1;

    // Example data loaded when the application starts
    public InMemoryRestaurantRepository() {
        save(new Restaurant(null, "Spice Garden", "Colombo 03", 6.9147, 79.8530));
        save(new Restaurant(null, "Pizza Corner", "Bambalapitiya", 6.8911, 79.8567));
        save(new Restaurant(null, "Burger Hub", "Nugegoda", 6.8649, 79.8997));
        save(new Restaurant(null, "Noodle House", "Dehiwala", 6.8518, 79.8650));
        save(new Restaurant(null, "Rice and Curry Kitchen", "Rajagiriya", 6.9094, 79.8918));
    }

    @Override
    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        return Optional.ofNullable(restaurants.get(id));
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        // A new restaurant has no ID yet, so give it the next one
        if (restaurant.getId() == null) {
            restaurant.setId(nextId++);
        }
        restaurants.put(restaurant.getId(), restaurant);
        return restaurant;
    }

    @Override
    public void deleteById(Long id) {
        restaurants.remove(id);
    }
}