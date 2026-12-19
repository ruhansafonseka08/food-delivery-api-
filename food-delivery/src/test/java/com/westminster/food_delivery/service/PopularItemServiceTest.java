package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.Order;
import com.westminster.food_delivery.model.PopularItemReport;
import com.westminster.food_delivery.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

// Tests for the popular items extension (F9)
@ExtendWith(MockitoExtension.class)
class PopularItemServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PopularItemService popularItemService;

    private final MenuItem curry = new MenuItem(1L, "Chicken Curry", 6.50, 1L);
    private final MenuItem rice = new MenuItem(2L, "Vegetable Rice", 5.00, 1L);
    private final MenuItem pizza = new MenuItem(3L, "Margherita Pizza", 8.50, 2L);

    // Curry is ordered 3 times, pizza once and rice once
    private List<Order> sampleOrders() {
        Order o1 = new Order(1L, "A", 1L, List.of(curry, rice), null, 1L, 10.0, "DELIVERED");
        Order o2 = new Order(2L, "B", 1L, List.of(curry), null, 2L, 10.0, "DELIVERED");
        Order o3 = new Order(3L, "C", 2L, List.of(curry, pizza), null, 3L, 10.0, "DELIVERED");
        return List.of(o1, o2, o3);
    }

    @Test
    void getPopularItems_ranksItemsByTimesOrdered() {
        when(orderRepository.findAll()).thenReturn(sampleOrders());

        List<PopularItemReport> result = popularItemService.getPopularItems(10);

        assertEquals(3, result.size());
        assertEquals("Chicken Curry", result.get(0).getItemName());
        assertEquals(3, result.get(0).getTimesOrdered());
    }

    @Test
    void getPopularItems_limitKeepsOnlyTopItems() {
        when(orderRepository.findAll()).thenReturn(sampleOrders());

        List<PopularItemReport> result = popularItemService.getPopularItems(2);

        assertEquals(2, result.size());
        // Pizza and rice are tied at 1, so the name order puts Margherita Pizza second
        assertEquals("Margherita Pizza", result.get(1).getItemName());
    }

    @Test
    void getPopularItems_limitBelowOne_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> popularItemService.getPopularItems(0));
    }
}