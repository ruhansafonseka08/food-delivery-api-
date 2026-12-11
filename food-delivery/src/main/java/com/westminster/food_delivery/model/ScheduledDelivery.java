package com.westminster.food_delivery.model;

import java.time.LocalDateTime;

// Delivery planned for a chosen time in the future
public class ScheduledDelivery extends Delivery {

    // The time the customer wants the food delivered
    private LocalDateTime scheduledTime;

    public ScheduledDelivery() {
    }

    public ScheduledDelivery(Long id, double distanceKm, LocalDateTime scheduledTime) {
        super(id, distanceKm);
        this.scheduledTime = scheduledTime;
    }

    @Override
    public double calculateFee() {
        // Base fee for scheduled delivery
        return 3.00;
    }

    @Override
    public String getDeliveryType() {
        return "SCHEDULED";
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
}