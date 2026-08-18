package com.airtribe.ridewise.model;

import com.airtribe.ridewise.util.IDGenerator;

/**
 * Represents a rider in the RideWise system.
 */
public class Rider {
    private long id;
    private String name;
    private Location location;

    public Rider(String name, Location location) {
        this.id = IDGenerator.generateRiderID();
        this.name = name;
        this.location = location;
    }

    public long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
    
}
