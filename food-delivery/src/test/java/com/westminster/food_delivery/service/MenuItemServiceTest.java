package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.Restaurant;
import com.westminster.food_delivery.repository.MenuItemRepository;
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

// Unit tests for MenuItemService, including the restaurant-to-menu-items lookup (F5)
@ExtendWith(MockitoExtension.class)
class MenuItemServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private MenuItemService menuItemService;

    private final Restaurant restaurant = new Restaurant(1L, "Spice Garden", "Colombo 03", 6.9, 79.8);

    @Test
    void getById_missingId_throwsNotFound() {
        when(menuItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> menuItemService.getById(99L));
    }

    @Test
    void getByRestaurantId_existingRestaurant_returnsItsMenuItems() {
        List<MenuItem> items = List.of(
                new MenuItem(1L, "Chicken Curry", 6.50, 1L),
                new MenuItem(2L, "Vegetable Rice", 5.00, 1L));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findByRestaurantId(1L)).thenReturn(items);

        List<MenuItem> result = menuItemService.getByRestaurantId(1L);

        assertEquals(2, result.size());
    }

    @Test
    void getByRestaurantId_missingRestaurant_throwsNotFound() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> menuItemService.getByRestaurantId(99L));
        verify(menuItemRepository, never()).findByRestaurantId(99L);
    }

    @Test
    void create_nullName_throwsBadRequestAndDoesNotSave() {
        // The empty constructor leaves name as null
        MenuItem item = new MenuItem();

        assertThrows(BadRequestException.class, () -> menuItemService.create(item));
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    void create_missingRestaurantId_throwsBadRequest() {
        MenuItem item = new MenuItem(null, "Chicken Curry", 6.50, null);

        assertThrows(BadRequestException.class, () -> menuItemService.create(item));
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    void create_unknownRestaurant_throwsNotFound() {
        MenuItem item = new MenuItem(null, "Chicken Curry", 6.50, 99L);
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> menuItemService.create(item));
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    void create_validItem_isSaved() {
        MenuItem item = new MenuItem(null, "Chicken Curry", 6.50, 1L);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(item);

        MenuItem result = menuItemService.create(item);

        assertEquals("Chicken Curry", result.getName());
        verify(menuItemRepository).save(item);
    }
}