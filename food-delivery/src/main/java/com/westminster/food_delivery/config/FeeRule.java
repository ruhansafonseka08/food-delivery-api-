package com.westminster.food_delivery.config;

// A rule that works out the delivery fee from the base fee and the distance
public interface FeeRule {

    // baseFee comes from the delivery type (e.g. Express); distanceKm is the trip length
    double apply(double baseFee, double distanceKm);
}