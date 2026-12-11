package com.westminster.food_delivery.model;

// Fast delivery with a higher base fee
public class ExpressDelivery extends Delivery {

    // Base fee for express delivery (will move to application.properties later)
    private static final double BASE_FEE = 5.00;

    public ExpressDelivery() {
    }

    public ExpressDelivery(Long id, double distanceKm) {
        super(id, distanceKm);
    }

    @Override
    public double calculateFee() {
        return BASE_FEE;
    }

    @Override
    public String getDeliveryType() {
        return "EXPRESS";
    }
}