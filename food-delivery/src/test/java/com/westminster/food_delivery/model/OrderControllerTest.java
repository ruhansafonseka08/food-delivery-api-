package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.ConflictException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Order;
import com.westminster.food_delivery.model.OrderRequest;
import com.westminster.food_delivery.model.OrderSummary;
import com.westminster.food_delivery.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests only the web layer of OrderController; the service is a mock.
// The goal is to check that each rule error becomes the right status code.
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    // MockMvc sends fake HTTP requests to the controller (no real server is started)
    @Autowired
    private MockMvc mockMvc;

    // Fake service that replaces the real OrderService, so we control what it returns or throws
    @MockitoBean
    private OrderService orderService;

    // A valid order request body as JSON, reused by the POST tests
    private static final String ORDER_JSON = "{"
            + "\"customerName\":\"Test Customer\","
            + "\"restaurantId\":1,"
            + "\"menuItemIds\":[1,2],"
            + "\"deliveryType\":\"EXPRESS\","
            + "\"distanceKm\":4.0}";

    // Success case: a valid order returns 201 Created with the saved order
    @Test
    void placeOrder_validRequest_returns201() throws Exception {
        // The fake service returns this order (total 18.50 = items 11.50 + fee 7.00)
        Order order = new Order(6L, "Test Customer", 1L, List.of(), null, 1L, 18.50, "PLACED");
        when(orderService.placeOrder(any(OrderRequest.class))).thenReturn(order);

        // Send POST /orders and check the status code and two fields of the JSON reply
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(18.5))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    // Rule 2: a courier already on a delivery causes a ConflictException, which must become 409
    @Test
    void placeOrder_courierBusy_returns409WithMessage() throws Exception {
        // Make the fake service throw the exception the real service throws for a busy courier
        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenThrow(new ConflictException("Courier 5 is already on a delivery"));

        // The GlobalExceptionHandler should turn it into 409 with the message in the JSON
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Courier 5 is already on a delivery"));
    }

    // Rule 1: items from different restaurants cause a BadRequestException, which must become 400
    @Test
    void placeOrder_itemsFromDifferentRestaurants_returns400() throws Exception {
        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenThrow(new BadRequestException(
                        "All items in an order must come from the same restaurant"));

        // The GlobalExceptionHandler should turn it into 400 with the message in the JSON
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("All items in an order must come from the same restaurant"));
    }

    // F4: asking for an order ID that does not exist must return 404 with a message, not a 500
    @Test
    void getById_missingId_returns404() throws Exception {
        when(orderService.getById(99L)).thenThrow(new NotFoundException("Order 99 not found"));

        mockMvc.perform(get("/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order 99 not found"));
    }

    // F8: the summary endpoint returns 200 with the totals the service calculated
    @Test
    void getSummary_returns200WithTotals() throws Exception {
        // 5 orders, 75.00 revenue, 15.00 average, 4 delivered and 1 still on delivery
        OrderSummary summary = new OrderSummary(5, 75.0, 15.0,
                Map.of("DELIVERED", 4L, "ON_DELIVERY", 1L));
        when(orderService.getSummary()).thenReturn(summary);

        mockMvc.perform(get("/orders/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders").value(5))
                .andExpect(jsonPath("$.totalRevenue").value(75.0));
    }
}