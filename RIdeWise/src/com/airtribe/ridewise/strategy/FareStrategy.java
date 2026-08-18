package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Strategy interface for calculating ride fares. Implementations may
 * apply different pricing rules (e.g., peak hour multipliers).
 */
public interface FareStrategy {
    public static final double BASE_FARE = 5.0; // Base fare in currency units
    public static final double PER_KM_RATE = 30.0; // Rate per kilometer
    double calculateFare(Ride ride);
}
