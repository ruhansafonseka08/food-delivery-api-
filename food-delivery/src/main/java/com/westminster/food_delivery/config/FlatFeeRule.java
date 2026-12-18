package com.westminster.food_delivery.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

// Standard rule: the distance does not change the fee.
// Used when fee.rule=flat (or when the property is missing).
@Component
@ConditionalOnProperty(name = "fee.rule", havingValue = "flat", matchIfMissing = true)
public class FlatFeeRule implements FeeRule {

    @Override
    public double apply(double baseFee, double distanceKm) {
        return baseFee;
    }
}