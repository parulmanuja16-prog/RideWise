package com.airtribe.ridewise.model;

import java.time.LocalDateTime;

/**
 * Simple receipt object returned after a ride is completed containing
 * the ride id, computed fare and generation timestamp.
 */
public class FareReceipt {
    private long rideId;
    private double fareAmount;
    private LocalDateTime generatedAt;
    
    public FareReceipt(long rideId, double fareAmount, LocalDateTime generatedAt) {
        this.rideId = rideId;
        this.fareAmount = fareAmount;
        this.generatedAt = generatedAt;
    }
    public long getRideId() {
        return rideId;
    }
    public void setRideId(long rideId) {
        this.rideId = rideId;
    }
    public double getFareAmount() {
        return fareAmount;
    }
    public void setFareAmount(double fareAmount) {
        this.fareAmount = fareAmount;
    }
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

      

}
