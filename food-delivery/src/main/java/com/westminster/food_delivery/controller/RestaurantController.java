package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.Restaurant;
import com.westminster.food_delivery.service.MenuItemService;
import com.westminster.food_delivery.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Handles HTTP requests for restaurants; no business logic here
@RestController
@RequestMapping("/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MenuItemService menuItemService;

    // Constructor injection
    public RestaurantController(RestaurantService restaurantService,
                                MenuItemService menuItemService) {
        this.restaurantService = restaurantService;
        this.menuItemService = menuItemService;
    }

    @Operation(summary = "List all restaurants")
    @GetMapping
    public List<Restaurant> getAll() {
        return restaurantService.getAll();
    }

    @Operation(summary = "Get a restaurant by ID")
    @GetMapping("/{id}")
    public Restaurant getById(@PathVariable Long id) {
        return restaurantService.getById(id);
    }

    @Operation(summary = "List the menu items of a restaurant")
    @GetMapping("/{id}/menu-items")
    public List<MenuItem> getMenuItems(@PathVariable Long id) {
        return menuItemService.getByRestaurantId(id);
    }

    @Operation(summary = "Create a restaurant")
    @PostMapping
    public ResponseEntity<Restaurant> create(@RequestBody Restaurant restaurant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.create(restaurant));
    }

    @Operation(summary = "Update a restaurant")
    @PutMapping("/{id}")
    public Restaurant update(@PathVariable Long id, @RequestBody Restaurant restaurant) {
        return restaurantService.update(id, restaurant);
    }

    @Operation(summary = "Delete a restaurant")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        restaurantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}