package com.airtribe.ridewise.model;

import com.airtribe.ridewise.util.IDGenerator;

/**
 * Represents a driver in the system including availability and completed ride count.
 */
public class Driver {

    private long driverId;
    private String name;
    private Location currentLocation;
    private long totalCompletedRides;
    private boolean isAvailable;

    public Driver(String name, Location currentLocation) {
        this.driverId = IDGenerator.generateDriverID();
        this.name = name;
        this.currentLocation = currentLocation;
        this.totalCompletedRides = 0;
        this.isAvailable = true; // By default, a new driver is available
    }

    public long getDriverId() {
        return driverId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public long getRidesCompleted() {
        return totalCompletedRides;
    }

    public void incrementCompletedRide() {
        this.totalCompletedRides++;
    }

}
