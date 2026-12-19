package com.westminster.food_delivery.service;

import com.westminster.food_delivery.config.FeeRule;
import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.ConflictException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.*;
import com.westminster.food_delivery.repository.CourierRepository;
import com.westminster.food_delivery.repository.MenuItemRepository;
import com.westminster.food_delivery.repository.OrderRepository;
import com.westminster.food_delivery.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests for OrderService; every repository and the fee rule are Mockito mocks
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private CourierRepository courierRepository;

    @Mock
    private FeeRule feeRule;

    private OrderService orderService;

    // A clock fixed at 18 Dec 2026, so "in the future" is predictable in tests
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-18T00:00:00Z"), ZoneId.of("UTC"));

    // Reused test data
    private final Restaurant restaurant = new Restaurant(1L, "Spice Garden", "Colombo 03", 6.9, 79.8);
    private final MenuItem curry = new MenuItem(1L, "Chicken Curry", 6.50, 1L);
    private final MenuItem rice = new MenuItem(2L, "Vegetable Rice", 5.00, 1L);
    private final MenuItem pizza = new MenuItem(3L, "Margherita Pizza", 8.50, 2L);

    @BeforeEach
    void setUp() {
        // Build the service by hand so it can use the fixed clock
        orderService = new OrderService(orderRepository, restaurantRepository,
                menuItemRepository, courierRepository, feeRule, clock);
    }

    // A valid request: 2 items from restaurant 1, express delivery, 4 km
    private OrderRequest validRequest() {
        OrderRequest request = new OrderRequest();
        request.setCustomerName("Test Customer");
        request.setRestaurantId(1L);
        request.setMenuItemIds(List.of(1L, 2L));
        request.setDeliveryType("EXPRESS");
        request.setDistanceKm(4.0);
        return request;
    }

    @Test
    void placeOrder_validRequest_savesOrderWithFeeAndBusyCourier() {
        Courier courier = new Courier(1L, "Kasun Perera", true);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(curry));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(rice));
        when(courierRepository.findAll()).thenReturn(List.of(courier));
        // Express base fee is 5.00; the fee rule adds 2.00 for 4 km, so the fee is 7.00
        when(feeRule.apply(5.0, 4.0)).thenReturn(7.0);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.placeOrder(validRequest());

        // Items 11.50 + fee 7.00 = 18.50
        assertEquals(18.50, result.getTotalPrice(), 0.001);
        assertEquals("PLACED", result.getStatus());
        assertEquals(1L, result.getCourierId());
        assertFalse(courier.isAvailable());
        verify(courierRepository).save(courier);
    }

    @Test
    void placeOrder_itemsFromDifferentRestaurants_throwsBadRequest() {
        OrderRequest request = validRequest();
        request.setMenuItemIds(List.of(1L, 3L));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(curry));
        when(menuItemRepository.findById(3L)).thenReturn(Optional.of(pizza));

        assertThrows(BadRequestException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_requestedCourierBusy_throwsConflict() {
        OrderRequest request = validRequest();
        request.setCourierId(5L);
        Courier busyCourier = new Courier(5L, "Ruwan Jayasinghe", false);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(curry));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(rice));
        when(courierRepository.findById(5L)).thenReturn(Optional.of(busyCourier));

        assertThrows(ConflictException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_noCourierAvailable_throwsConflict() {
        Courier busyCourier = new Courier(5L, "Ruwan Jayasinghe", false);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(curry));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(rice));
        when(courierRepository.findAll()).thenReturn(List.of(busyCourier));

        assertThrows(ConflictException.class, () -> orderService.placeOrder(validRequest()));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_missingRestaurant_throwsNotFound() {
        OrderRequest request = validRequest();
        request.setRestaurantId(99L);
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.placeOrder(request));
    }

    @Test
    void placeOrder_noItems_throwsBadRequest() {
        OrderRequest request = validRequest();
        request.setMenuItemIds(List.of());

        assertThrows(BadRequestException.class, () -> orderService.placeOrder(request));
    }

    @Test
    void placeOrder_scheduledTimeInPast_throwsBadRequest() {
        OrderRequest request = validRequest();
        request.setDeliveryType("SCHEDULED");
        // The fixed clock says it is 18 Dec 2026, so 17 Dec is in the past
        request.setScheduledTime(LocalDateTime.of(2026, 12, 17, 10, 0));
        Courier courier = new Courier(1L, "Kasun Perera", true);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(curry));
        when(menuItemRepository.findById(2L)).thenReturn(Optional.of(rice));
        when(courierRepository.findAll()).thenReturn(List.of(courier));

        assertThrows(BadRequestException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getById_missingId_throwsNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.getById(99L));
    }

    @Test
    void getSummary_calculatesTotalsAndGroupsByStatus() {
        Order o1 = new Order(1L, "A", 1L, List.of(), null, 1L, 10.00, "DELIVERED");
        Order o2 = new Order(2L, "B", 1L, List.of(), null, 2L, 20.00, "DELIVERED");
        Order o3 = new Order(3L, "C", 1L, List.of(), null, 3L, 30.00, "ON_DELIVERY");
        when(orderRepository.findAll()).thenReturn(List.of(o1, o2, o3));

        OrderSummary summary = orderService.getSummary();

        assertEquals(3, summary.getTotalOrders());
        assertEquals(60.00, summary.getTotalRevenue(), 0.001);
        assertEquals(20.00, summary.getAverageOrderValue(), 0.001);
        assertEquals(2L, summary.getOrdersByStatus().get("DELIVERED"));
    }
}