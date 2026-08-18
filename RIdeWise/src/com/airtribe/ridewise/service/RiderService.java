package com.airtribe.ridewise.service;

import java.util.concurrent.CopyOnWriteArrayList;

import com.airtribe.ridewise.exception.InputDataNotValidException;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;

/**
 * Service managing rider registration and lookup.
 * <p>
 * Implemented as a simple in-memory singleton suitable for the demo.
 * </p>
 */
public class RiderService {
    private static RiderService instance;
    private static CopyOnWriteArrayList<Rider> riders = new CopyOnWriteArrayList<>();
    private RiderService() {}

    /**
     * Returns the singleton instance.
     *
     * @return shared RiderService
     */
    public static RiderService getInstance() {
        if (instance == null) {
            synchronized (RiderService.class) {
                if (instance == null) {
                    instance = new RiderService();
                }
            }
        }
        return instance;
    }

    /**
     * Registers a new rider with the provided name and location.
     *
     * @param name rider's name
     * @param latitude rider's latitude
     * @param longitude rider's longitude
     * @return created {@link Rider}
     */
    public Rider  registerRider(String name, double latitude, double longitude){
        Rider rider = new Rider(name, new Location(latitude, longitude));
        riders.add(rider);
        return rider;
    }

    /**
     * Retrieves a rider by id.
     *
     * @param riderId id of the rider
     * @return matching {@link Rider}
     * @throws InputDataNotValidException when no rider is found
     */
    public Rider getRiderById(long riderId) throws InputDataNotValidException {
        for (Rider rider : riders) {
            if (rider.getId() == riderId) {
                return rider;
            }
        }
       throw new InputDataNotValidException("Rider not found with id: "+riderId);
    }

}
