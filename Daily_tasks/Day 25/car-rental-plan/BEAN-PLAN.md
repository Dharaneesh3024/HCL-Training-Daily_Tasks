# Car Rental - Spring Bean Plan

Plan of the beans the car rental project needs when it moves to Spring, and how each one is injected. It follows the services already built in the core Java app and the functional requirements FR1 to FR8.

## Rules

- Constructor injection only. Dependencies are final fields and every bean has a single constructor.
- Every bean depends on an interface where there is more than one possible implementation.
- Services never depend on each other in a circle. The direction is repository, then service, then controller.
- Stateless beans are singletons. Only objects that hold per-request state are prototypes.

## Configuration Beans

Defined with @Bean inside one @Configuration class, because they are plain library or value types.

| Bean | Scope | Purpose |
|------|-------|---------|
| Clock | singleton | One time source injected wherever dates are needed, so tests can fix the time |
| BillingRates | singleton | Late fee factor, fuel rate per percent and excess km rate |

## Repositories

Stereotype @Repository, singleton. They hold data only and have no collaborators for now. The in-memory versions can later be replaced by database versions without changing the services.

| Bean | Stores |
|------|--------|
| VehicleRepository | Vehicles and branches |
| CustomerRepository | Customers and licences |
| BookingRepository | Bookings |
| PickupRepository | Pickup records |
| ReturnRepository | Return records and inspection notes |
| MaintenanceBlockRepository | Maintenance blocks |

## Strategy Beans

Stereotype @Component, singleton. Each implements ChargePolicy and Spring injects all of them as a List, ordered with @Order.

| Bean | Rule |
|------|------|
| LateFeePolicy | 1.5 times the daily rate per late day |
| FuelPolicy | Charge per percent of fuel missing |
| ExcessKmPolicy | Charge per km above the free allowance |

A new charge rule is a new class. BillingService does not change.

| Bean | Stereotype | Purpose |
|------|------------|---------|
| LicenceValidator | @Component | Checks licence format and expiry before booking |

## Notification Beans

NotificationSender is an interface with two implementations.

| Bean | Marking | Used for |
|------|---------|----------|
| EmailSender | @Primary | Booking confirmations and bills |
| SmsSender | @Qualifier("smsSender") at the point of use | Pickup and return reminders |

## Services

Stereotype @Service, singleton, constructor injected.

| Bean | Requirement | Injected with |
|------|-------------|---------------|
| FleetAdminService | FR1 branches and vehicles | VehicleRepository |
| AvailabilityService | FR2 search | VehicleRepository, BookingRepository, MaintenanceBlockRepository |
| BookingService | FR3 booking | CustomerRepository, VehicleRepository, BookingRepository, AvailabilityService, LicenceValidator |
| RentalService | FR4 pickup, FR5 return | BookingRepository, PickupRepository, ReturnRepository, BillingService |
| BillingService | FR6 charges | List of ChargePolicy, BillingRates, ObjectProvider of BillBuilder |
| MaintenanceService | FR7 blocking | VehicleRepository, MaintenanceBlockRepository, BookingRepository |
| UtilisationService | FR8 utilisation percent | VehicleRepository, BookingRepository, Clock |
| WaitlistService | Waitlist when nothing is free | BookingRepository, NotificationSender |
| BookingNotifier | Messages to customers | EmailSender through @Primary, SmsSender through @Qualifier |

## Prototype Bean

| Bean | Scope | Reason |
|------|-------|--------|
| BillBuilder | prototype | Collects the rental amount and extra charges for one bill, so it must not be shared between requests |

A prototype cannot be injected straight into a singleton, because the singleton would keep the first instance forever. BillingService receives an ObjectProvider of BillBuilder through its constructor and asks for a new one for every bill.

## Lifecycle

| Bean | Callback | Purpose |
|------|----------|---------|
| SampleDataLoader | @PostConstruct | Fills the repositories with branches, vehicles and customers at startup |
| BookingNotifier | @PreDestroy | Flushes pending messages before shutdown |

## Dependency Flow

```
Repositories  <-  AvailabilityService  <-  BookingService
                                       <-  MaintenanceService
              <-  RentalService  <-  BillingService  <-  ChargePolicy beans
              <-  UtilisationService
              <-  WaitlistService  <-  NotificationSender (EmailSender, SmsSender)
```

Circular dependencies are avoided. BookingService uses AvailabilityService and never RentalService, and RentalService uses the repositories and BillingService directly.
