package com.westminster.food_delivery.model;

// Normal delivery with the lowest base fee
public class StandardDelivery extends Delivery {

    // Base fee for standard delivery (will move to application.properties later)
    private static final double BASE_FEE = 2.00;

    public StandardDelivery() {
    }

    public StandardDelivery(Long id, double distanceKm) {
        super(id, distanceKm);
    }

    @Override
    public double calculateFee() {
        return BASE_FEE;
    }

    @Override
    public String getDeliveryType() {
        return "STANDARD";
    }
}