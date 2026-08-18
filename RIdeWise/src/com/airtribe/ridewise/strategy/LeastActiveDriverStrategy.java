package com.airtribe.ridewise.strategy;

import java.util.List;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

/**
 * Matching strategy that favors the least active driver (fewest completed rides).
 */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {
    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver leastActiveDriver = drivers.get(0);
        for (Driver driver : drivers) {
            if (driver.getRidesCompleted() < leastActiveDriver.getRidesCompleted()) {
                leastActiveDriver = driver;
            }
        }
        return leastActiveDriver;
    }

}
