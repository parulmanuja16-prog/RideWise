package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Default fare strategy applying a base fare plus a per-kilometer charge.
 */
public class DefaultFareStrategy implements FareStrategy {
   

    @Override
    public double calculateFare(Ride ride) {
        double distanceFare = ride.getDistance() * PER_KM_RATE;
        return BASE_FARE + distanceFare ;
    }

}
