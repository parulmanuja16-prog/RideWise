# RideWise — Class Model

This document describes the main classes, packages and relationships used in the RideWise demo application.

## Package layout

- `com.airtribe.ridewise.model` — domain objects (Rider, Driver, Ride, Location, FareReceipt)
- `com.airtribe.ridewise.service` — in-memory singleton services (RiderService, DriverService, RideService)
- `com.airtribe.ridewise.strategy` — strategy interfaces and implementations for ride matching and fare calculation
- `com.airtribe.ridewise.util` — utility helpers (IDGenerator, DateUtil)
- `com.airtribe.ridewise.exception` — domain exceptions
- `com.airtribe.ridewise` — application entry (`App.java`) and docs

## Main classes & responsibilities

- Rider (model)
	- Represents a rider with id, name and `Location`.
- Driver (model)
	- Represents a driver with id, name, `Location`, availability and completed ride count.
- Ride (model)
	- Represents a ride request/trip. References `Rider`, `Driver`, distance and `RideStatus`.
- Location (model)
	- Simple latitude/longitude holder and `distanceTo(...)` helper.
- FareReceipt (model)
	- Receipt returned when a ride is completed (rideId, fareAmount, timestamp).

- RiderService (service)
	- Register and lookup riders (singleton, in-memory).
- DriverService (service)
	- Register, lookup and manage driver availability (singleton, in-memory).
- RideService (service)
	- Request/book/cancel/complete rides, uses `FareStrategy` and `RideMatchingStrategy`.

- RideMatchingStrategy (strategy interface)
	- `findDriver(Rider, List<Driver>)` — implementations: `NearestDriverStrategy`, `LeastActiveDriverStrategy`.
- FareStrategy (strategy interface)
	- `calculateFare(Ride)` — implementations: `DefaultFareStrategy`, `PeakHourFareStrategy`.
- FareStrategySelector
	- Chooses a `FareStrategy` (simple time-of-day selector).

- IDGenerator (util)
	- Thread-safe id generation using `AtomicLong`.
- DateUtil (util)
	- Small date formatting helper used for display.

## Relationships (summary)

- `Ride` -> `Rider` (association)
- `Ride` -> `Driver` (association)
- `RideService` uses `RiderService` and `DriverService` to fetch participants
- `RideService` depends on `RideMatchingStrategy` to select driver
- `RideService` depends on `FareStrategy` to compute fare

## Class diagram (simplified)

```mermaid
classDiagram
		class Rider {
				+long id
				+String name
				+Location location
		}
		class Driver {
				+long driverId
				+String name
				+Location currentLocation
				+boolean isAvailable
				+long ridesCompleted
		}
		class Ride {
				+long rideId
				+Rider rider
				+Driver driver
				+double distance
				+RideStatus status
		}
		class RiderService
		class DriverService
		class RideService
		class RideMatchingStrategy
		class NearestDriverStrategy
		class LeastActiveDriverStrategy
		class FareStrategy
		class DefaultFareStrategy
		class PeakHourFareStrategy
		class IDGenerator
		class Location
		class FareReceipt

		RiderService --> Rider
		DriverService --> Driver
		RideService --> Ride
		RideService --> RiderService
		RideService --> DriverService
		RideService --> RideMatchingStrategy
		RideService --> FareStrategy
		Ride --> Rider
		Ride --> Driver
		Ride --> RideStatus
		NearestDriverStrategy --|> RideMatchingStrategy
		LeastActiveDriverStrategy --|> RideMatchingStrategy
		DefaultFareStrategy --|> FareStrategy
		PeakHourFareStrategy --|> FareStrategy
		IDGenerator <.. Rider
		IDGenerator <.. Driver
		IDGenerator <.. Ride
```

## Notes

- The system is intentionally simple and uses in-memory collections and singletons for demonstration and testing. For production usage replace in-memory stores with persistent repositories and implement stronger concurrency and validation.

 