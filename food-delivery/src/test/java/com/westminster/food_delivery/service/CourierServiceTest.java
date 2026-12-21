package com.westminster.food_delivery.service;

import com.westminster.food_delivery.exception.BadRequestException;
import com.westminster.food_delivery.exception.NotFoundException;
import com.westminster.food_delivery.model.Courier;
import com.westminster.food_delivery.repository.CourierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit tests for CourierService, including the availability search (F8)
@ExtendWith(MockitoExtension.class)
class CourierServiceTest {

    @Mock
    private CourierRepository courierRepository;

    @InjectMocks
    private CourierService courierService;

    // Two available couriers and one busy courier
    private List<Courier> sampleCouriers() {
        return List.of(
                new Courier(1L, "Kasun Perera", true),
                new Courier(2L, "Nimal Silva", false),
                new Courier(3L, "Amal Fernando", true));
    }

    @Test
    void getAll_noFilter_returnsEveryCourier() {
        when(courierRepository.findAll()).thenReturn(sampleCouriers());

        List<Courier> result = courierService.getAll(null);

        assertEquals(3, result.size());
    }

    @Test
    void getAll_availableTrue_returnsOnlyAvailableCouriers() {
        when(courierRepository.findAll()).thenReturn(sampleCouriers());

        List<Courier> result = courierService.getAll(true);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(Courier::isAvailable));
    }

    @Test
    void getAll_availableFalse_returnsOnlyBusyCouriers() {
        when(courierRepository.findAll()).thenReturn(sampleCouriers());

        List<Courier> result = courierService.getAll(false);

        assertEquals(1, result.size());
        assertEquals("Nimal Silva", result.get(0).getName());
    }

    @Test
    void getById_missingId_throwsNotFound() {
        when(courierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> courierService.getById(99L));
    }

    @Test
    void create_nullName_throwsBadRequestAndDoesNotSave() {
        // The empty constructor leaves name as null
        Courier courier = new Courier();

        assertThrows(BadRequestException.class, () -> courierService.create(courier));
        verify(courierRepository, never()).save(any(Courier.class));
    }

    @Test
    void delete_missingId_throwsNotFoundAndDoesNotDelete() {
        when(courierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> courierService.delete(99L));
        verify(courierRepository, never()).deleteById(99L);
    }
}