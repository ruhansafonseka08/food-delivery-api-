package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.MenuItem;

import java.util.List;

// Repository interface for menu items; it gets most methods from CrudStore
public interface MenuItemRepository extends CrudStore<MenuItem, Long> {

    // All menu items that belong to one restaurant
    List<MenuItem> findByRestaurantId(Long restaurantId);
}