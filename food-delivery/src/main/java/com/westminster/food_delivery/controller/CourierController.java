package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.model.Courier;
import com.westminster.food_delivery.service.CourierService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Handles HTTP requests for couriers; no business logic here
@RestController
@RequestMapping("/couriers")
public class CourierController {

    private final CourierService courierService;

    // Constructor injection
    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @Operation(summary = "List couriers; use ?available=true or false to search by availability")
    @GetMapping
    public List<Courier> getAll(@RequestParam(required = false) Boolean available) {
        return courierService.getAll(available);
    }

    @Operation(summary = "Get a courier by ID")
    @GetMapping("/{id}")
    public Courier getById(@PathVariable Long id) {
        return courierService.getById(id);
    }

    @Operation(summary = "Create a courier")
    @PostMapping
    public ResponseEntity<Courier> create(@RequestBody Courier courier) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courierService.create(courier));
    }

    @Operation(summary = "Update a courier")
    @PutMapping("/{id}")
    public Courier update(@PathVariable Long id, @RequestBody Courier courier) {
        return courierService.update(id, courier);
    }

    @Operation(summary = "Delete a courier")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courierService.delete(id);
        return ResponseEntity.noContent().build();
    }
}