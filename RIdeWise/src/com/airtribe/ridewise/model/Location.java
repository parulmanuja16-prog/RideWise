package com.airtribe.ridewise.model;

/**
 * Simple geographic location holder used by riders and drivers.
 */
public class Location {
    private double latitude;
    private double longitude;

    public Location(double lat, double lon) {
        this.latitude = lat;
        this.longitude = lon;
    }

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    public String toString() {
        return String.format("(%.3f, %.3f)", latitude, longitude);
    }

    // For "distance" estimation (Pythagorean for demo)
    public double distanceTo(Location other) {
        double dLat = this.latitude - other.latitude;
        double dLon = this.longitude - other.longitude;
        return Math.sqrt(dLat*dLat + dLon*dLon);
    }
}
