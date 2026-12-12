package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.Restaurant;

// Repository interface for restaurants; it gets all its methods from CrudStore
public interface RestaurantRepository extends CrudStore<Restaurant, Long> {
}