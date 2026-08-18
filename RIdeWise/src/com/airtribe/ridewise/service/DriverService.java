package com.airtribe.ridewise.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.airtribe.ridewise.exception.InputDataNotValidException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;

/**
 * Service responsible for driver registration, lookup and availability management.
 * <p>
 * Backed by an in-memory thread-safe list for demonstration purposes.
 * </p>
 */
public class DriverService {
    private static DriverService instance;
    private static CopyOnWriteArrayList<Driver> drivers = new CopyOnWriteArrayList <>();
    private DriverService(){}

    /**
     * Returns the singleton instance.
     *
     * @return shared DriverService
     */
    public static DriverService getInstance() {
        if (instance == null) {
            instance = new DriverService();
        }
        return instance;
    }

    /**
     * Registers a new driver with the given name and location.
     *
     * @param name driver's name
     * @param currentLocation driver's current location
     * @return created {@link Driver}
     */
    public Driver registerDriver(String name, Location currentLocation) {
        Driver driver = new Driver(name, currentLocation);
        drivers.add(driver);
        return driver;
    }

    /**
     * Finds a driver by id.
     *
     * @param driverId id of the driver
     * @return matching {@link Driver}
     * @throws InputDataNotValidException when no driver is found
     */
    public Driver getDriverById(long driverId) throws InputDataNotValidException {
        for (Driver driver : drivers) {
            if (driver.getDriverId() == driverId) {
                return driver;
            }
        }
        throw new InputDataNotValidException("Driver not found with id: " + driverId);
    }

    /**
     * Updates availability for a driver.
     *
     * @param driverId id of the driver
     * @param isAvailable new availability
     * @return updated {@link Driver}
     * @throws InputDataNotValidException when driver not found
     */
    public Driver updateAvailability(long driverId, boolean isAvailable) throws InputDataNotValidException {
        Driver driver = getDriverById(driverId);
        driver.setAvailable(isAvailable);
        return driver;
    }

    /**
     * Returns a list of currently available drivers.
     *
     * @return list of available drivers
     */
    public List<Driver> getAvailableDrivers() {
        List<Driver> availableDrivers = new ArrayList<>();
        for (Driver driver : drivers) {
            if (driver.isAvailable()) {
                availableDrivers.add(driver);
            }
        }
        return availableDrivers;
    }

}
