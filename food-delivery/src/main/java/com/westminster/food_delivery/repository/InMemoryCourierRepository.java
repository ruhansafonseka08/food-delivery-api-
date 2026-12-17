package com.westminster.food_delivery.repository;

import com.westminster.food_delivery.model.Courier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// In-memory implementation: data is kept in a Map and lost when the app stops
@Repository
public class InMemoryCourierRepository implements CourierRepository {

    // Stores couriers by ID
    private final Map<Long, Courier> couriers = new HashMap<>();

    // Next ID to give to a new courier
    private long nextId = 1;

    // Example data loaded at start-up (the last courier is busy, to test the 409 rule)
    public InMemoryCourierRepository() {
        save(new Courier(null, "Kasun Perera", true));
        save(new Courier(null, "Nimal Silva", true));
        save(new Courier(null, "Amal Fernando", true));
        save(new Courier(null, "Saman Kumara", true));
        save(new Courier(null, "Ruwan Jayasinghe", false));
    }

    @Override
    public List<Courier> findAll() {
        return new ArrayList<>(couriers.values());
    }

    @Override
    public Optional<Courier> findById(Long id) {
        return Optional.ofNullable(couriers.get(id));
    }

    @Override
    public Courier save(Courier courier) {
        // A new courier has no ID yet, so give it the next one
        if (courier.getId() == null) {
            courier.setId(nextId++);
        }
        couriers.put(courier.getId(), courier);
        return courier;
    }

    @Override
    public void deleteById(Long id) {
        couriers.remove(id);
    }
}