package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.Courier;

// Repository interface for couriers; it gets all its methods from CrudStore
public interface CourierRepository extends CrudStore<Courier, Long> {
}