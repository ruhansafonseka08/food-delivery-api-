package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.MenuItem;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// In-memory implementation: data is kept in a Map and lost when the app stops
@Repository
public class InMemoryMenuItemRepository implements MenuItemRepository {

    // Stores menu items by ID
    private final Map<Long, MenuItem> menuItems = new HashMap<>();

    // Next ID to give to a new menu item
    private long nextId = 1;

    // Example data loaded at start-up (restaurant IDs 1 to 5 match the seeded restaurants)
    public InMemoryMenuItemRepository() {
        save(new MenuItem(null, "Chicken Curry", 6.50, 1L));
        save(new MenuItem(null, "Vegetable Rice", 5.00, 1L));
        save(new MenuItem(null, "Margherita Pizza", 8.50, 2L));
        save(new MenuItem(null, "Pepperoni Pizza", 9.50, 2L));
        save(new MenuItem(null, "Cheese Burger", 7.00, 3L));
        save(new MenuItem(null, "Chicken Burger", 7.50, 3L));
        save(new MenuItem(null, "Chicken Noodles", 6.00, 4L));
        save(new MenuItem(null, "Seafood Noodles", 8.00, 4L));
        save(new MenuItem(null, "Rice and Curry", 5.50, 5L));
        save(new MenuItem(null, "Egg Hoppers", 4.00, 5L));
    }

    @Override
    public List<MenuItem> findAll() {
        return new ArrayList<>(menuItems.values());
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        return Optional.ofNullable(menuItems.get(id));
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        // A new menu item has no ID yet, so give it the next one
        if (menuItem.getId() == null) {
            menuItem.setId(nextId++);
        }
        menuItems.put(menuItem.getId(), menuItem);
        return menuItem;
    }

    @Override
    public void deleteById(Long id) {
        menuItems.remove(id);
    }

    @Override
    public List<MenuItem> findByRestaurantId(Long restaurantId) {
        // Keep only the items whose restaurantId matches
        return menuItems.values().stream()
                .filter(item -> item.getRestaurantId().equals(restaurantId))
                .toList();
    }
}