package com.airtribe.ridewise.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe id generator for riders, drivers and rides.
 * <p>
 * IDs are generated using {@link AtomicLong} counters and are suitable for
 * use in this in-memory demo application.
 * </p>
 */
public class IDGenerator {

    private static IDGenerator instance;
    private static AtomicLong riderID = new AtomicLong(0);
    private static AtomicLong driverID = new AtomicLong(0);
    private static AtomicLong rideID = new AtomicLong(0);

    private IDGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns the singleton instance of the ID generator.
     *
     * @return the shared {@link IDGenerator}
     */
    public static IDGenerator getInstance() {
        if (instance == null) {
            synchronized (IDGenerator.class) {
                if (instance == null) {
                    instance = new IDGenerator();
                }
            }
        }
        return instance;
    }

    /**
     * Generates the next rider id.
     *
     * @return next rider id
     */
    public static long generateRiderID() {
        return riderID.incrementAndGet();
    }

    /**
     * Generates the next driver id.
     *
     * @return next driver id
     */
    public static long generateDriverID() {
        return driverID.incrementAndGet();
    }

    /**
     * Generates the next ride id.
     *
     * @return next ride id
     */
    public static long generateRideID() {
        return rideID.incrementAndGet();
    }
}
