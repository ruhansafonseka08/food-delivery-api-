package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.repository.MenuItemRepository;
import com.westminster.food_delivery.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Business logic for menu items
@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    // Constructor injection: Spring gives us both repositories
    public MenuItemService(MenuItemRepository menuItemRepository,
                           RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    // Throws NotFoundException (404) if the ID does not exist
    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item " + id + " not found"));
    }

    public MenuItem create(MenuItem menuItem) {
        checkMenuItem(menuItem);
        // The repository gives the new menu item its ID
        menuItem.setId(null);
        return menuItemRepository.save(menuItem);
    }

    public MenuItem update(Long id, MenuItem updated) {
        MenuItem existing = getById(id);
        checkMenuItem(updated);
        existing.setName(updated.getName());
        existing.setPrice(updated.getPrice());
        existing.setRestaurantId(updated.getRestaurantId());
        return menuItemRepository.save(existing);
    }

    public void delete(Long id) {
        // Check it exists first so a missing ID returns 404
        getById(id);
        menuItemRepository.deleteById(id);
    }

    // Menu items of one restaurant; throws NotFoundException (404) if the restaurant does not exist
    public List<MenuItem> getByRestaurantId(Long restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant " + restaurantId + " not found"));
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    // Input checks: name not empty, price not negative, restaurant must exist
    private void checkMenuItem(MenuItem menuItem) {
        if (menuItem.getName() == null || menuItem.getName().isEmpty()) {
            throw new BadRequestException("Menu item name must not be empty");
        }
        if (menuItem.getPrice() < 0) {
            throw new BadRequestException("Price must not be negative");
        }
        if (menuItem.getRestaurantId() == null) {
            throw new BadRequestException("Restaurant ID is required");
        }
        restaurantRepository.findById(menuItem.getRestaurantId())
                .orElseThrow(() -> new NotFoundException(
                        "Restaurant " + menuItem.getRestaurantId() + " not found"));
    }
}