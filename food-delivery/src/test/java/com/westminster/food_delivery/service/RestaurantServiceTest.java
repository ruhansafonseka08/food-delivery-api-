package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Restaurant;
import com.westminster.food_delivery.repository.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests for RestaurantService; the repository is a Mockito mock (no real data used)
@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    // Fake repository created by Mockito
    @Mock
    private RestaurantRepository restaurantRepository;

    // The real service, with the fake repository injected into its constructor
    @InjectMocks
    private RestaurantService restaurantService;

    @Test
    void getAll_returnsAllRestaurants() {
        Restaurant r1 = new Restaurant(1L, "Spice Garden", "Colombo 03", 6.9, 79.8);
        Restaurant r2 = new Restaurant(2L, "Pizza Corner", "Bambalapitiya", 6.8, 79.8);
        when(restaurantRepository.findAll()).thenReturn(List.of(r1, r2));

        List<Restaurant> result = restaurantService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void getById_existingId_returnsRestaurant() {
        Restaurant r1 = new Restaurant(1L, "Spice Garden", "Colombo 03", 6.9, 79.8);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(r1));

        Restaurant result = restaurantService.getById(1L);

        assertEquals("Spice Garden", result.getName());
    }

    @Test
    void getById_missingId_throwsNotFound() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> restaurantService.getById(99L));
    }

    @Test
    void create_nullName_throwsBadRequestAndDoesNotSave() {
        // The empty constructor leaves name as null
        Restaurant restaurant = new Restaurant();

        assertThrows(BadRequestException.class, () -> restaurantService.create(restaurant));
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @Test
    void create_validRestaurant_isSaved() {
        Restaurant restaurant = new Restaurant(null, "Burger Hub", "Nugegoda", 6.8, 79.9);
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        Restaurant result = restaurantService.create(restaurant);

        assertEquals("Burger Hub", result.getName());
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void update_existingRestaurant_changesName() {
        Restaurant existing = new Restaurant(1L, "Old Name", "Colombo 03", 6.9, 79.8);
        Restaurant updated = new Restaurant(null, "New Name", "Colombo 04", 6.9, 79.8);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant result = restaurantService.update(1L, updated);

        assertEquals("New Name", result.getName());
    }

    @Test
    void delete_missingId_throwsNotFoundAndDoesNotDelete() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> restaurantService.delete(99L));
        verify(restaurantRepository, never()).deleteById(99L);
    }
}