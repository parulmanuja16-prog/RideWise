package com.airtribe.ridewise.strategy;

import java.time.LocalDateTime;

/**
 * Simple selector that chooses an appropriate {@link FareStrategy}
 * based on the current time (e.g., peak hours).
 */
public class FareStrategySelector {
    private FareStrategySelector() {
        /* This utility class should not be instantiated */
    }

    /**
     * Selects and returns an appropriate fare strategy for the current time.
     *
     * @return chosen {@link FareStrategy}
     */
    public static FareStrategy selectStrategy() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        if ((hour >= 8 && hour < 10) || (hour >= 17 && hour < 20)) {
            return new PeakHourFareStrategy();
        }
        return new DefaultFareStrategy();
    }
    
}
