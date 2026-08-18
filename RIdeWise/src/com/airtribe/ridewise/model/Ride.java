package com.airtribe.ridewise.model;

import com.airtribe.ridewise.enums.RideStatus;
import com.airtribe.ridewise.util.IDGenerator;

/**
 * Represents a ride taken (or requested) in the system.
 */
public class Ride {
    private long rideId;
    private Rider rider;
    private Driver driver;
    private double distance;
    private RideStatus status; // true for active, false for completed

    public Ride(Rider rider, Driver driver, double distance) {
        this.rideId = IDGenerator.generateRideID();
        this.rider = rider;
        this.driver = driver;
        this.distance = distance;
        this.status = RideStatus.REQUESTED;
    }

    public long getRideId() {
        return rideId;
    }

    
    public Rider getRider() {
        return rider;
    }

    public void setRider(Rider rider) {
        this.rider = rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    
}
