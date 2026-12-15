package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Restaurant;
import com.westminster.food_delivery.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Business logic for restaurants (the controller calls this, this calls the repository)
@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    // Constructor injection: Spring gives us the repository
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> getAll() {
        return restaurantRepository.findAll();
    }

    // Throws NotFoundException (404) if the ID does not exist
    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant " + id + " not found"));
    }

    public Restaurant create(Restaurant restaurant) {
        checkRestaurant(restaurant);
        // The repository gives the new restaurant its ID
        restaurant.setId(null);
        return restaurantRepository.save(restaurant);
    }

    public Restaurant update(Long id, Restaurant updated) {
        Restaurant existing = getById(id);
        checkRestaurant(updated);
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        existing.setLatitude(updated.getLatitude());
        existing.setLongitude(updated.getLongitude());
        return restaurantRepository.save(existing);
    }

    public void delete(Long id) {
        // Check it exists first so a missing ID returns 404
        getById(id);
        restaurantRepository.deleteById(id);
    }

    // Input check: name must not be null or empty
    private void checkRestaurant(Restaurant restaurant) {
        if (restaurant.getName() == null || restaurant.getName().isEmpty()) {
            throw new BadRequestException("Restaurant name must not be empty");
        }
    }
}