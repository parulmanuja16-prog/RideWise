package com.airtribe.ridewise.strategy;

import java.util.List;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

/**
 * Strategy interface for selecting a driver for a given rider from a list
 * of candidates.
 */
public interface RideMatchingStrategy {
    Driver findDriver(Rider rider, List<Driver> drivers);

}
