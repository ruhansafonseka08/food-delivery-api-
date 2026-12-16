package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.MenuItem;

// Repository interface for menu items; it gets all its methods from CrudStore
public interface MenuItemRepository extends CrudStore<MenuItem, Long> {
}