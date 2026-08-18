package com.airtribe.ridewise.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.airtribe.ridewise.enums.RideStatus;
import com.airtribe.ridewise.exception.InputDataNotValidException;
import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.strategy.FareStrategySelector;


/**
 * Service responsible for managing rides within the application.
 * <p>
 * This class is implemented as a thread-safe singleton and provides
 * methods to request, book, complete, cancel and query rides. It
 * delegates fare calculation to a configured {@link FareStrategy}
 * and uses a thread-safe {@link java.util.concurrent.CopyOnWriteArrayList}
 * to store ride records.
 * </p>
 */
public class RideService {
    /** Thread-safe list holding all rides created by this service. */
    private final CopyOnWriteArrayList<Ride> rides = new CopyOnWriteArrayList<>();

    /** Strategy used to calculate fares for completed rides. */
    private FareStrategy fareStrategy;

    private RideService() {
        this.fareStrategy = FareStrategySelector.selectStrategy();
    }

    private static RideService instance;

    public static RideService getInstance() {
        if (instance == null) {
            synchronized (RideService.class) {
                if (instance == null) {
                    instance = new RideService();
                }
            }
        }
        return instance;
    }


    /**
     * Requests a ride for the rider identified by {@code riderId}.
     * <p>
     * The method locates the rider, finds available drivers, uses the
     * provided {@link RideMatchingStrategy} to pick a driver and then
     * books the ride.
     * </p>
     *
     * @param riderId the id of the rider requesting a ride
     * @param rideMatchingStrategy strategy used to match a rider to a driver
     * @return the booked {@link Ride} with status {@link com.airtribe.ridewise.enums.RideStatus#ASSIGNED}
     * @throws InputDataNotValidException when the rider cannot be found or input is invalid
     * @throws NoDriverAvailableException when no drivers are available or no suitable driver is found
     */
    public Ride requestRide(long riderId, RideMatchingStrategy rideMatchingStrategy) throws InputDataNotValidException, NoDriverAvailableException {
        RiderService riderService = RiderService.getInstance();
        Rider rider = riderService.getRiderById(riderId);

        DriverService driverService = DriverService.getInstance();
        List<Driver> availableDrivers = driverService.getAvailableDrivers();
        if (availableDrivers == null || availableDrivers.isEmpty()) {
            throw new NoDriverAvailableException("No available drivers at the moment");
        }

        Driver assignedDriver = rideMatchingStrategy.findDriver(rider, availableDrivers);
        if (assignedDriver == null) {
            throw new NoDriverAvailableException("No suitable driver found");
        }
        double distance = rider.getLocation().distanceTo(assignedDriver.getCurrentLocation());
        return bookRide(rider, assignedDriver, distance);
    }

    /**
     * Books a ride by creating a {@link Ride} instance, marking the driver
     * as unavailable and storing the ride in the internal list.
     *
     * @param rider the rider for the ride
     * @param driver the driver assigned to the ride
     * @param distance the distance between rider and driver (or trip distance)
     * @return the created {@link Ride}
     */
    public Ride bookRide(Rider rider, Driver driver, double distance) {
        driver.setAvailable(false);
        Ride ride = new Ride(rider, driver, distance);
        ride.setStatus(RideStatus.ASSIGNED);
        rides.add(ride);
        return ride;
    }

    /**
     * Calculates fare for the provided ride using the configured {@link FareStrategy}.
     *
     * @param ride the ride to calculate fare for
     * @return the computed fare amount
     */
    public double calculateFare(Ride ride)  {
        return fareStrategy.calculateFare(ride);
    }
   
    /**
     * Completes the ride identified by {@code rideId}, marks the driver as available,
     * increments the driver's completed ride counter and returns a {@link FareReceipt}.
     *
     * @param rideId the id of the ride to complete
     * @return a {@link FareReceipt} containing the ride id, fare amount and timestamp
     * @throws InputDataNotValidException if the ride cannot be found or is already completed
     */
    public FareReceipt completeRide(long rideId) throws InputDataNotValidException {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InputDataNotValidException("Ride already completed");
        }

        ride.setStatus(RideStatus.COMPLETED);
        Driver driver = ride.getDriver();
        driver.setAvailable(true);
        driver.incrementCompletedRide();

        double fareAmount = calculateFare(ride);
        return new FareReceipt(ride.getRideId(), fareAmount, LocalDateTime.now());
    }

    /**
     * Cancels the ride identified by {@code rideId}. If the ride has an
     * assigned driver the driver will be marked available again.
     *
     * @param rideId the id of the ride to cancel
     * @throws InputDataNotValidException if the ride cannot be found, is already completed or already cancelled
     */
    public void cancelRide(long rideId) throws InputDataNotValidException {
        Ride ride = getRideById(rideId);
        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InputDataNotValidException("Cannot cancel a completed ride");
        }
        if (ride.getStatus() == RideStatus.CANCELLED) {
            throw new InputDataNotValidException("Ride already cancelled");
        }

        ride.setStatus(RideStatus.CANCELLED);
        Driver driver = ride.getDriver();
        if (driver != null) {
            driver.setAvailable(true);
        }
    }




    /**
     * Retrieves a ride by its identifier.
     *
     * @param rideId the id of the ride to retrieve
     * @return the {@link Ride} matching the id
     * @throws InputDataNotValidException if no ride is found with the given id
     */
    public Ride getRideById(long rideId) throws InputDataNotValidException {
        for (Ride ride : rides) {
            if (ride.getRideId() == rideId) {
                return ride;
            }
        }
        throw new InputDataNotValidException("Ride not found with id: " + rideId);
    }

    /**
     * Returns an unmodifiable view of all rides managed by this service.
     *
     * @return an unmodifiable {@link java.util.List} of {@link Ride}
     */
    public List<Ride> getAllRides() {
        return Collections.unmodifiableList(rides);
    }
}
