# SOLID Design Reflection

This document explains how the SOLID principles are applied in the project and points to the relevant packages/classes.

1) Single Responsibility Principle (SRP)

- Each class has one reason to change:
	- Model classes (`Rider`, `Driver`, `Ride`, `FareReceipt`) only hold data: [src/com/airtribe/ridewise/model/Rider.java](src/com/airtribe/ridewise/model/Rider.java), [src/com/airtribe/ridewise/model/Driver.java](src/com/airtribe/ridewise/model/Driver.java), [src/com/airtribe/ridewise/model/Ride.java](src/com/airtribe/ridewise/model/Ride.java).
	- Service classes manage use-cases and orchestration: `RiderService`, `DriverService`, `RideService` in [src/com/airtribe/ridewise/service](src/com/airtribe/ridewise/service).
	- Utility classes handle cross-cutting concerns: `IDGenerator`, `DateUtil` in [src/com/airtribe/ridewise/util](src/com/airtribe/ridewise/util).

2) Open/Closed Principle (OCP)

- Core services are open for extension but closed for modification by using strategy interfaces:
	- Add new matching logic by implementing `RideMatchingStrategy` (e.g., `NearestDriverStrategy`, `LeastActiveDriverStrategy`) in [src/com/airtribe/ridewise/strategy](src/com/airtribe/ridewise/strategy).
	- Add new pricing rules by implementing `FareStrategy` (e.g., `DefaultFareStrategy`, `PeakHourFareStrategy`).
	- `RideService` composes these strategies (injected via constructor) so new behaviors are added without editing the service code: [src/com/airtribe/ridewise/service/RideService.java](src/com/airtribe/ridewise/service/RideService.java).

3) Liskov Substitution Principle (LSP)

- Implementations of strategy interfaces can be substituted without breaking clients:
	- Any `RideMatchingStrategy` implementation returns a `Driver` usable by `RideService`.
	- Any `FareStrategy` returns a numeric fare that the caller treats uniformly. This is enforced by minimal, well-defined interfaces in [src/com/airtribe/ridewise/strategy](src/com/airtribe/ridewise/strategy).

4) Interface Segregation Principle (ISP)

- Interfaces are small and focused:
	- `RideMatchingStrategy` exposes only `findDriver(...)` for matching behavior.
	- `FareStrategy` exposes only `calculateFare(...)` for pricing.
	- Services (`RiderService`, `DriverService`, `RideService`) expose specific use-case methods (register, list, request, complete) rather than a large monolithic API.

5) Dependency Inversion Principle (DIP)

- High-level modules (`RideService`) depend on abstractions (strategy interfaces) not concrete implementations. Strategies are injected into `RideService` via constructor injection, enabling testability and swapping implementations easily: [src/com/airtribe/ridewise/service/RideService.java](src/com/airtribe/ridewise/service/RideService.java).

Concrete examples and supporting design choices

- Exceptions separate error handling from business logic: `NoDriverAvailableException`, `InputDataNotValidException` in [src/com/airtribe/ridewise/exception](src/com/airtribe/ridewise/exception).
- Enums encapsulate domain values (`RideStatus`, `VehicleType`) in [src/com/airtribe/ridewise/enums](src/com/airtribe/ridewise/enums).
- The console `Main` (menu) uses only the service layer to interact with the domain, keeping UI and business logic decoupled: [src/com/airtribe/ridewise/App.java](src/com/airtribe/ridewise/App.java).

Resulting benefits

- Easy to add new matching or pricing algorithms without modifying core services.
- Services are testable and replaceable thanks to constructor injection and small interfaces.
- Low coupling and high cohesion make the codebase maintainable and readable.

