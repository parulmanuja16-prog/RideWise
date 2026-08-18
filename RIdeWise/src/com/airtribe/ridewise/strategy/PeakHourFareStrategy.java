package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Fare strategy which applies a peak-hour multiplier to the default fare.
 */
public class PeakHourFareStrategy implements FareStrategy {
    private static final double PEAK_HOUR_MULTIPLIER = 1.5;

    @Override
    public double calculateFare(Ride ride) {
        double distanceFare = ride.getDistance() * PER_KM_RATE;
        double baseFare = BASE_FARE + distanceFare;
        return baseFare * PEAK_HOUR_MULTIPLIER;
    }

}
