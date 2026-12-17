package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Courier;
import com.westminster.food_delivery.repository.CourierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Business logic for couriers
@Service
public class CourierService {

    private final CourierRepository courierRepository;

    // Constructor injection: Spring gives us the repository
    public CourierService(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    // Search: if available is given, keep only couriers with that availability (uses a stream)
    public List<Courier> getAll(Boolean available) {
        List<Courier> couriers = courierRepository.findAll();
        if (available == null) {
            return couriers;
        }
        return couriers.stream()
                .filter(courier -> courier.isAvailable() == available)
                .toList();
    }

    // Throws NotFoundException (404) if the ID does not exist
    public Courier getById(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Courier " + id + " not found"));
    }

    public Courier create(Courier courier) {
        checkCourier(courier);
        // The repository gives the new courier its ID
        courier.setId(null);
        return courierRepository.save(courier);
    }

    public Courier update(Long id, Courier updated) {
        Courier existing = getById(id);
        checkCourier(updated);
        existing.setName(updated.getName());
        existing.setAvailable(updated.isAvailable());
        return courierRepository.save(existing);
    }

    public void delete(Long id) {
        // Check it exists first so a missing ID returns 404
        getById(id);
        courierRepository.deleteById(id);
    }

    // Input check: name must not be null or empty
    private void checkCourier(Courier courier) {
        if (courier.getName() == null || courier.getName().isEmpty()) {
            throw new BadRequestException("Courier name must not be empty");
        }
    }
}