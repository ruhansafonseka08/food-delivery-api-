package com.westminster.food_delivery.controller;

import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Restaurant;
import com.westminster.food_delivery.service.MenuItemService;
import com.westminster.food_delivery.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests only the web layer of RestaurantController; the services are mocks
@WebMvcTest(RestaurantController.class)
class RestaurantControllerTest {

    // Sends fake HTTP requests to the controller
    @Autowired
    private MockMvc mockMvc;

    // Fake services that replace the real ones in this test
    @MockitoBean
    private RestaurantService restaurantService;

    @MockitoBean
    private MenuItemService menuItemService;

    @Test
    void getAll_returns200AndRestaurantList() throws Exception {
        Restaurant restaurant = new Restaurant(1L, "Spice Garden", "Colombo 03", 6.9, 79.8);
        when(restaurantService.getAll()).thenReturn(List.of(restaurant));

        mockMvc.perform(get("/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Spice Garden"));
    }

    @Test
    void getById_missingId_returns404WithMessage() throws Exception {
        when(restaurantService.getById(99L))
                .thenThrow(new NotFoundException("Restaurant 99 not found"));

        mockMvc.perform(get("/restaurants/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Restaurant 99 not found"));
    }

    @Test
    void create_validBody_returns201() throws Exception {
        Restaurant saved = new Restaurant(6L, "Burger Hub", "Nugegoda", 6.8, 79.9);
        when(restaurantService.create(any(Restaurant.class))).thenReturn(saved);

        String body = "{\"name\":\"Burger Hub\",\"address\":\"Nugegoda\","
                + "\"latitude\":6.8,\"longitude\":79.9}";

        mockMvc.perform(post("/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
    }
}