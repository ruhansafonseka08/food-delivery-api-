package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.PopularItemReport;
import com.westminster.food_delivery.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// Personal extension (F9): reports which menu items are ordered the most
@Service
public class PopularItemService {

    private final OrderRepository orderRepository;

    // Constructor injection
    public PopularItemService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Returns the top items by number of times ordered (uses streams)
    public List<PopularItemReport> getPopularItems(int limit) {
        if (limit < 1) {
            throw new BadRequestException("Limit must be at least 1");
        }

        return orderRepository.findAll().stream()
                // Turn all orders into one stream of ordered items
                .flatMap(order -> order.getItems().stream())
                // Count how many times each item name appears
                .collect(Collectors.groupingBy(MenuItem::getName, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new PopularItemReport(entry.getKey(), entry.getValue()))
                // Most ordered first; if tied, sort by name
                .sorted(Comparator.comparingLong(PopularItemReport::getTimesOrdered).reversed()
                        .thenComparing(PopularItemReport::getItemName))
                .limit(limit)
                .toList();
    }
}