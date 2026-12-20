package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.PopularItemReport;
import com.westminster.food_delivery.service.MenuItemService;
import com.westminster.food_delivery.service.PopularItemService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Handles HTTP requests for menu items; no business logic here
@RestController
@RequestMapping("/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;
    private final PopularItemService popularItemService;

    // Constructor injection
    public MenuItemController(MenuItemService menuItemService,
                              PopularItemService popularItemService) {
        this.menuItemService = menuItemService;
        this.popularItemService = popularItemService;
    }

    @Operation(summary = "List all menu items")
    @GetMapping
    public List<MenuItem> getAll() {
        return menuItemService.getAll();
    }

    @Operation(summary = "Most popular menu items by number of orders (extension); use ?limit=3")
    @GetMapping("/popular")
    public List<PopularItemReport> getPopular(@RequestParam(defaultValue = "3") int limit) {
        return popularItemService.getPopularItems(limit);
    }

    @Operation(summary = "Get a menu item by ID")
    @GetMapping("/{id}")
    public MenuItem getById(@PathVariable Long id) {
        return menuItemService.getById(id);
    }

    @Operation(summary = "Create a menu item")
    @PostMapping
    public ResponseEntity<MenuItem> create(@RequestBody MenuItem menuItem) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(menuItem));
    }

    @Operation(summary = "Update a menu item")
    @PutMapping("/{id}")
    public MenuItem update(@PathVariable Long id, @RequestBody MenuItem menuItem) {
        return menuItemService.update(id, menuItem);
    }

    @Operation(summary = "Delete a menu item")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}