package com.westminster.food_delivery.repository;

import java.util.List;
import java.util.Optional;

// Generic interface: T is the type stored (e.g. Restaurant), ID is the type of its ID (e.g. Long)
public interface CrudStore<T, ID> {

    // Get every item
    List<T> findAll();

    // Get one item by ID; Optional is empty if it does not exist
    Optional<T> findById(ID id);

    // Add a new item or replace an existing one
    T save(T item);

    // Remove an item by ID
    void deleteById(ID id);
}