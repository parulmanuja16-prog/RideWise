package com.airtribe.ridewise;
/**
 * Simple command-line application for exercising the RideWise services.
 * <p>
 * Provides a text menu to register riders and drivers, request/cancel/complete
 * rides and view system state. This class contains only a basic interactive
 * demo harness and is not intended for production use.
 * </p>
 */
import java.util.List;
import java.util.Scanner;

import com.airtribe.ridewise.exception.InputDataNotValidException;
import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.LeastActiveDriverStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.DateUtil;

public class App {
    static Scanner scanner = new Scanner(System.in);
    static RiderService riderService = RiderService.getInstance();
    static DriverService driverService = DriverService.getInstance();
    static RideService rideService= RideService.getInstance();
    
    public static void main(String[] args) {
    

        while (true) {
            printMainMenu();
            int choice;
            try {
                choice = readInt(scanner, "Choose an option", 1, 9);
           
            switch (choice) {
                case 1:
                    addRider();
                    break;
                case 2:
                    addDriver();
                    break;
                case 3:
                    viewAvailableDrivers();
                    break;
                case 4:
                    requestRide("nearest");
                    break;
                case 5:
                    requestRide("least_active");
                    break;
                case 6:
                    cancelRide();
                    break;
                case 7:
                    completeRide();
                    break;
                case 8:
                    viewRides();
                    break;
                case 9:
                    System.out.println("Exiting RideWise. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Unknown option. Please select a number between 1 and 8.");
            }
             } catch (InputDataNotValidException e) {
               System.out.println(e.getMessage());
            }

            System.out.println();
        }
    }

    private static void printMainMenu() {
        System.out.println("=== RideWise Main Menu ===");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride for the nearest available driver");
        System.out.println("5. Request Ride for the Least active driver");
        System.out.println("6. Cancel Ride");
        System.out.println("7. Complete Ride");
        System.out.println("8. View Rides");
        System.out.println("9. Exit");
    }

    private static void addRider() {
        System.out.println("-- Add Rider --");
             
        try {
            String name = readString("Enter rider name");
            double latitude = readDouble("Enter rider latitude");
            double longitude = readDouble("Enter rider longitude");
            if (latitude < -90 || latitude > 90) {
                System.out.println("Invalid latitude. It must be between -90 and 90.");
                return;
            }
            if (longitude < -180 || longitude > 180) {
                System.out.println("Invalid longitude. It must be between -180 and 180.");
                return;
            }
    
            Rider rider = riderService.registerRider(name, latitude, longitude);
            System.out.println("Rider added successfully. Rider ID: " + rider.getId());
        } catch (InputDataNotValidException e) {
            System.out.println("Unable to add rider: " + e.getMessage());
        }
    }

    private static void addDriver() {
        System.out.println("-- Add Driver --");
        try {
            String name = readString("Enter driver name");
            double latitude = readDouble("Enter driver latitude");
            double longitude = readDouble("Enter driver longitude");

            if (latitude < -90 || latitude > 90) {
                System.out.println("Invalid latitude. It must be between -90 and 90.");
                return;
            }
            if (longitude < -180 || longitude > 180) {
                System.out.println("Invalid longitude. It must be between -180 and 180.");
                return;
            }
            Driver driver = driverService.registerDriver(name, new Location(latitude, longitude));
            System.out.println("Driver added successfully. Driver ID: " + driver.getDriverId());
        } catch (InputDataNotValidException e) {
            System.out.println("Unable to add driver: " + e.getMessage());
        } 
    }

    private static void viewAvailableDrivers() {
        System.out.println("-- Available Drivers --");
        List<Driver> drivers = driverService.getAvailableDrivers();
        if (drivers.isEmpty()) {
            System.out.println("No drivers are currently available.");
            return;
        }
        for (Driver driver : drivers) {
            System.out.println(String.format("ID: %d | Name: %s | Location: %s | Rides Completed: %d",
                    driver.getDriverId(), driver.getName(), driver.getCurrentLocation(), driver.getRidesCompleted()));
        }
    }
    

    private static void requestRide(String type) {
        System.out.println("-- Request Ride --");
        RideMatchingStrategy strategy = null;
        if(type.equals("nearest")) {
            strategy = new NearestDriverStrategy();
        } else if(type.equals("least_active")) {
            strategy = new LeastActiveDriverStrategy();
        } 
        try {
            long riderId = readLong("Enter rider ID");          
        
            Ride ride = rideService.requestRide(riderId, strategy);
            System.out.println("Ride requested successfully.");
            System.out.println(String.format("Ride ID: %d | Rider: %s | Driver: %s | Distance: %.2f | Status: %s",
                    ride.getRideId(), ride.getRider().getName(), ride.getDriver().getName(), ride.getDistance(), ride.getStatus()));
        } catch (InputDataNotValidException | NoDriverAvailableException e) {
            System.out.println("Unable to request ride: " + e.getMessage());
        }
    }

    private static void completeRide() {
        System.out.println("-- Complete Ride --");
        try {
            long rideId = readLong("Enter ride ID");
        
            FareReceipt receipt = rideService.completeRide(rideId);
            System.out.println("Ride completed successfully.");
            System.out.println(String.format("Ride ID: %d | Fare: %.2f | Completed At: %s",
                    receipt.getRideId(), receipt.getFareAmount(), DateUtil.dateToString(receipt.getGeneratedAt())));
        } catch (InputDataNotValidException e) {
            System.out.println("Unable to complete ride: " + e.getMessage());
        }
    }

    private static void cancelRide() {
        System.out.println("-- Cancel Ride --");
        try {
            long rideId = readLong("Enter ride ID");
            rideService.cancelRide(rideId);
            System.out.println("Ride cancelled successfully.");
        } catch (InputDataNotValidException e) {
            System.out.println("Unable to cancel ride: " + e.getMessage());
        }
    }

    private static void viewRides() {
        System.out.println("-- All Rides --");
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("No rides have been requested yet.");
            return;
        }
        System.out.println("Ride ID | Rider ID | Rider Name | Driver ID | Driver Name | Distance | Status");
        System.out.println("--------+----------+------------+-----------+-------------+----------+--------");
        for (Ride ride : rides) {
            System.out.println(String.format("%7d | %8d | %-10s | %9d | %-11s | %8.2f | %s",
                    ride.getRideId(), ride.getRider().getId(), ride.getRider().getName(),
                    ride.getDriver().getDriverId(), ride.getDriver().getName(),
                    ride.getDistance(), ride.getStatus()));
        }
    }


    private static String readString(String prompt) {
        System.out.print(prompt + ": ");
        String value = scanner.nextLine().trim();
        while (value.isEmpty()) {
            System.out.print("Invalid input. " + prompt + ": ");
            value = scanner.nextLine().trim();
        }
        return value;
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) throws InputDataNotValidException {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    throw new InputDataNotValidException("Invalid selection. Please enter a valid number between " + min + " and " + max + ".");
                }
                return value;
            } catch (NumberFormatException e) {
                 throw new InputDataNotValidException("Please enter a valid number.");            }
        }
    }

    private static long readLong(String prompt) throws InputDataNotValidException {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                throw new InputDataNotValidException("Invalid number. Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) throws InputDataNotValidException {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();           
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                throw new InputDataNotValidException("Invalid number. Please enter a valid decimal value.");
            }
        }
    }
}
