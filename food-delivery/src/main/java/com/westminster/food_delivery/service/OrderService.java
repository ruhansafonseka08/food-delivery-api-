package com.westminster.food_delivery.service;

import com.westminster.food_delivery.config.FeeRule;
import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.ConflictException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Courier;
import com.westminster.food_delivery.model.Delivery;
import com.westminster.food_delivery.model.ExpressDelivery;
import com.westminster.food_delivery.model.MenuItem;
import com.westminster.food_delivery.model.Order;
import com.westminster.food_delivery.model.OrderRequest;
import com.westminster.food_delivery.model.OrderSummary;
import com.westminster.food_delivery.model.ScheduledDelivery;
import com.westminster.food_delivery.model.StandardDelivery;
import com.westminster.food_delivery.repository.CourierRepository;
import com.westminster.food_delivery.repository.MenuItemRepository;
import com.westminster.food_delivery.repository.OrderRepository;
import com.westminster.food_delivery.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Business logic for orders, including the key operation: place an order and assign a courier
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final CourierRepository courierRepository;
    private final FeeRule feeRule;
    private final Clock clock;

    // Constructor injection: Spring gives us everything the service needs
    public OrderService(OrderRepository orderRepository,
                        RestaurantRepository restaurantRepository,
                        MenuItemRepository menuItemRepository,
                        CourierRepository courierRepository,
                        FeeRule feeRule,
                        Clock clock) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
        this.courierRepository = courierRepository;
        this.feeRule = feeRule;
        this.clock = clock;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    // Throws NotFoundException (404) if the ID does not exist
    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }

    // Marks an order as delivered and makes its courier available again
    public Order completeOrder(Long id) {
        // 404 if the order does not exist
        Order order = getById(id);

        // A delivered order cannot be completed twice (409)
        if ("DELIVERED".equals(order.getStatus())) {
            throw new ConflictException("Order " + id + " is already delivered");
        }

        order.setStatus("DELIVERED");

        // Free the courier who was assigned to this order
        if (order.getCourierId() != null) {
            courierRepository.findById(order.getCourierId()).ifPresent(courier -> {
                courier.setAvailable(true);
                courierRepository.save(courier);
            });
        }

        return orderRepository.save(order);
    }

    // Summary using streams: count, total revenue, average and orders grouped by status
    public OrderSummary getSummary() {
        List<Order> orders = orderRepository.findAll();

        // Add up the total price of every order
        double totalRevenue = orders.stream()
                .mapToDouble(Order::getTotalPrice)
                .sum();

        // Average order value (0 if there are no orders, to avoid dividing by zero)
        double average = orders.isEmpty() ? 0.0 : totalRevenue / orders.size();

        // Count how many orders have each status, e.g. {"DELIVERED": 4, "ON_DELIVERY": 1}
        Map<String, Long> byStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));

        return new OrderSummary(
                orders.size(),
                Math.round(totalRevenue * 100.0) / 100.0,
                Math.round(average * 100.0) / 100.0,
                byStatus);
    }

    // The key business operation: checks every rule first, and only saves if all are met
    public Order placeOrder(OrderRequest request) {

        // Step 1: check the input
        if (request.getCustomerName() == null || request.getCustomerName().isEmpty()) {
            throw new BadRequestException("Customer name must not be empty");
        }
        if (request.getMenuItemIds() == null || request.getMenuItemIds().isEmpty()) {
            throw new BadRequestException("An order needs at least one menu item");
        }
        if (request.getDistanceKm() < 0) {
            throw new BadRequestException("Distance must not be negative");
        }

        // Step 2: find the restaurant (404 if it does not exist)
        if (request.getRestaurantId() == null) {
            throw new BadRequestException("Restaurant ID is required");
        }
        restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new NotFoundException(
                        "Restaurant " + request.getRestaurantId() + " not found"));

        // Step 3: find the items; Rule 1 - all items must come from the same restaurant (400)
        List<MenuItem> items = new ArrayList<>();
        for (Long itemId : request.getMenuItemIds()) {
            MenuItem item = menuItemRepository.findById(itemId)
                    .orElseThrow(() -> new NotFoundException("Menu item " + itemId + " not found"));
            if (!item.getRestaurantId().equals(request.getRestaurantId())) {
                throw new BadRequestException(
                        "All items in an order must come from the same restaurant");
            }
            items.add(item);
        }

        // Step 4: Rule 2 - find a courier who is not already on a delivery (409)
        Courier courier = findFreeCourier(request.getCourierId());

        // Step 5: work out the price
        Delivery delivery = createDelivery(request);
        // Polymorphism: calculateFee() runs the version of the actual delivery type
        double deliveryFee = feeRule.apply(delivery.calculateFee(), delivery.getDistanceKm());
        double itemsTotal = items.stream().mapToDouble(MenuItem::getPrice).sum();
        double total = Math.round((itemsTotal + deliveryFee) * 100.0) / 100.0;

        // Step 6: all rules are met, so change the data: courier becomes busy, order is saved
        courier.setAvailable(false);
        courierRepository.save(courier);

        Order order = new Order(null, request.getCustomerName(), request.getRestaurantId(),
                items, delivery, courier.getId(), total, "PLACED");
        return orderRepository.save(order);
    }

    // Finds the courier to assign; throws ConflictException (409) if the courier is busy
    private Courier findFreeCourier(Long requestedCourierId) {
        if (requestedCourierId != null) {
            Courier courier = courierRepository.findById(requestedCourierId)
                    .orElseThrow(() -> new NotFoundException(
                            "Courier " + requestedCourierId + " not found"));
            if (!courier.isAvailable()) {
                throw new ConflictException(
                        "Courier " + requestedCourierId + " is already on a delivery");
            }
            return courier;
        }
        // No courier requested: use the first available one
        return courierRepository.findAll().stream()
                .filter(Courier::isAvailable)
                .findFirst()
                .orElseThrow(() -> new ConflictException("No courier is available right now"));
    }

    // Creates the right Delivery subclass for the requested type
    private Delivery createDelivery(OrderRequest request) {
        String type = request.getDeliveryType();
        if (type == null) {
            throw new BadRequestException("Delivery type is required");
        }
        switch (type.toUpperCase()) {
            case "STANDARD":
                return new StandardDelivery(null, request.getDistanceKm());
            case "EXPRESS":
                return new ExpressDelivery(null, request.getDistanceKm());
            case "SCHEDULED":
                LocalDateTime time = request.getScheduledTime();
                if (time == null || !time.isAfter(LocalDateTime.now(clock))) {
                    throw new BadRequestException("Scheduled time must be in the future");
                }
                return new ScheduledDelivery(null, request.getDistanceKm(), time);
            default:
                throw new BadRequestException(
                        "Delivery type must be STANDARD, EXPRESS or SCHEDULED");
        }
    }
}