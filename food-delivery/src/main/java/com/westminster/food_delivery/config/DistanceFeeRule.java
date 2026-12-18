package com.westminster.food_delivery.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

// Variant A: fee = base fee + (distance in km x rate per km).
// Used when fee.rule=distance.
@Component
@ConditionalOnProperty(name = "fee.rule", havingValue = "distance")
public class DistanceFeeRule implements FeeRule {

    // Rate per km, read from application.properties
    private final double ratePerKm;

    // Constructor injection of the property value
    public DistanceFeeRule(@Value("${fee.rate-per-km}") double ratePerKm) {
        this.ratePerKm = ratePerKm;
    }

    @Override
    public double apply(double baseFee, double distanceKm) {
        return baseFee + distanceKm * ratePerKm;
    }
}