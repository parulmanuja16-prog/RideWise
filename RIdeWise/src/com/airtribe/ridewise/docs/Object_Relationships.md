# Object Relationships

This document describes the main domain objects in RideWise and how they relate to each other and to services/strategies.

## Models

- **Rider**: has a `Location`. A `Rider` can have many `Ride` instances over time. Referenced by `Ride`.
- **Driver**: has a `Location`, availability flag and completed-ride counter. A `Driver` can be assigned to many `Ride` instances over time. Referenced by `Ride`.
- **Ride**: central entity that references one `Rider` and one `Driver`, stores `distance` and `RideStatus`. Created and managed by `RideService`.
- **Location**: value object used by both `Rider` and `Driver`; exposes `distanceTo()` used by matching strategies.
- **FareReceipt**: produced when a `Ride` is completed; contains `rideId`, `fareAmount` and timestamp.

## Relationships (summary)

- `Rider` 1 --- * `Ride` (a rider may have many rides; each ride holds a reference to its rider)
- `Driver` 1 --- * `Ride` (a driver may service many rides; each ride holds its assigned driver)
- `Ride` -- uses --> `RideStatus` (enum: REQUESTED, ASSIGNED, COMPLETED, CANCELLED)
- `RideService` --creates/holds--> `Ride` (stores rides in an internal list)
- `RideService` --uses--> `RiderService` and `DriverService` for lookup and availability
- `RideService` --delegates fare calc--> `FareStrategy` (selected via `FareStrategySelector`)
- `RideMatchingStrategy` implementations (e.g., `NearestDriverStrategy`, `LeastActiveDriverStrategy`) --choose--> `Driver` from available drivers

## Services & interactions

- **RiderService**: register and lookup `Rider` instances (in-memory list).
- **DriverService**: register and manage `Driver` instances and availability.
- **RideService**: coordinates the ride lifecycle:
	- Requests a ride: looks up `Rider`, obtains available drivers from `DriverService`, uses a `RideMatchingStrategy` to pick a driver, then books a `Ride`.
	- Booking: marks `Driver` as unavailable and persists the `Ride`.
	- Completion: marks ride status `COMPLETED`, marks `Driver` available, increments driver's completed count, computes fare via `FareStrategy`, and returns a `FareReceipt`.
	- Cancellation: sets ride status `CANCELLED` and marks the assigned `Driver` available again.

## Strategies

- **RideMatchingStrategy**: interface for driver selection. Implementations include:
	- `NearestDriverStrategy` — selects geographically nearest driver using `Location.distanceTo()`.
	- `LeastActiveDriverStrategy` — selects driver with fewest completed rides.
- **FareStrategy**: interface for fare calculation. Implementations:
	- `DefaultFareStrategy` — base fare + per-km rate.
	- `PeakHourFareStrategy` — applies a peak-hour multiplier.
- **FareStrategySelector**: chooses `FareStrategy` based on current time.

## Exceptions and validation

- `InputDataNotValidException`: thrown when requested entities (rider/driver/ride) cannot be found or invalid operations occur.
- `NoDriverAvailableException`: thrown when matching finds no suitable/available driver.

## Notes

- Persistent storage: current implementation uses in-memory thread-safe lists (`CopyOnWriteArrayList`) for demo purposes.
- IDs are generated via `IDGenerator` for `Driver`, `Rider`, and `Ride`.

For implementation details see the service and model classes in `src/com/airtribe/ridewise/`.

