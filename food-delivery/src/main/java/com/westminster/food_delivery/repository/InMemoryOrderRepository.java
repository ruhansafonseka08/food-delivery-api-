package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.ExpressDelivery;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.Order;
import com.westminster.food_delivery.model.ScheduledDelivery;
import com.westminster.food_delivery.model.StandardDelivery;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// In-memory implementation: data is kept in a Map and lost when the app stops
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    // Stores orders by ID
    private final Map<Long, Order> orders = new HashMap<>();

    // Next ID to give to a new order
    private long nextId = 1;

    // Example data loaded at start-up.
    // Total = item prices + the delivery type's base fee (courier 5 is the busy courier)
    public InMemoryOrderRepository() {
        save(new Order(null, "Dilini Wickramasinghe", 1L,
                List.of(new MenuItem(1L, "Chicken Curry", 6.50, 1L),
                        new MenuItem(2L, "Vegetable Rice", 5.00, 1L)),
                new StandardDelivery(1L, 3.0), 1L, 13.50, "DELIVERED"));

        save(new Order(null, "Chamara Bandara", 2L,
                List.of(new MenuItem(3L, "Margherita Pizza", 8.50, 2L)),
                new ExpressDelivery(2L, 2.0), 2L, 13.50, "DELIVERED"));

        save(new Order(null, "Hiruni Rajapaksa", 3L,
                List.of(new MenuItem(5L, "Cheese Burger", 7.00, 3L),
                        new MenuItem(6L, "Chicken Burger", 7.50, 3L)),
                new ScheduledDelivery(3L, 4.5, LocalDateTime.of(2026, 12, 20, 19, 0)),
                3L, 17.50, "DELIVERED"));

        save(new Order(null, "Tharindu Gunawardena", 4L,
                List.of(new MenuItem(7L, "Chicken Noodles", 6.00, 4L),
                        new MenuItem(8L, "Seafood Noodles", 8.00, 4L)),
                new StandardDelivery(4L, 1.5), 4L, 16.00, "DELIVERED"));

        save(new Order(null, "Sanduni Herath", 5L,
                List.of(new MenuItem(9L, "Rice and Curry", 5.50, 5L),
                        new MenuItem(10L, "Egg Hoppers", 4.00, 5L)),
                new ExpressDelivery(5L, 2.5), 5L, 14.50, "ON_DELIVERY"));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public Order save(Order order) {
        // A new order has no ID yet, so give it the next one
        if (order.getId() == null) {
            order.setId(nextId++);
        }
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public void deleteById(Long id) {
        orders.remove(id);
    }
}