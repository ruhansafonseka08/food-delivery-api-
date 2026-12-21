package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.model.Order;
import com.westminster.food_delivery.model.OrderRequest;
import com.westminster.food_delivery.model.OrderSummary;
import com.westminster.food_delivery.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Handles HTTP requests for orders; no business logic here
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    // Constructor injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Key business operation: returns 201 when the order is placed
    @Operation(summary = "Place an order and assign a courier")
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }

    @Operation(summary = "List all orders")
    @GetMapping
    public List<Order> getAll() {
        return orderService.getAll();
    }

    // Summary endpoint (F8); written before /{id} so "summary" is not read as an ID
    @Operation(summary = "Summary of all orders: count, total revenue, average and orders by status")
    @GetMapping("/summary")
    public OrderSummary getSummary() {
        return orderService.getSummary();
    }

    @Operation(summary = "Get an order by ID")
    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    // Marks the order as delivered and frees its courier
    @Operation(summary = "Mark an order as delivered and free its courier")
    @PutMapping("/{id}/complete")
    public Order completeOrder(@PathVariable Long id) {
        return orderService.completeOrder(id);
    }
}