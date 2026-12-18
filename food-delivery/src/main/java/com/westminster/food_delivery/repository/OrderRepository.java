package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.Order;

// Repository interface for orders; it gets all its methods from CrudStore
public interface OrderRepository extends CrudStore<Order, Long> {
}