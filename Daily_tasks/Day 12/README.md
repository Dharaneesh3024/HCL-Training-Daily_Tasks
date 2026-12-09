# Day 12 - Assessment 1: Core Java Car Rental

A plain Java 17 console application implementing two core flows of the car rental project. It brings together the fundamentals, OOP, exception handling and collections work from Days 1 to 11.

## Project Structure

```
src/com/dharan/rental/
  Main.java
  model/         Vehicle, Hatchback, Sedan, Suv, Customer, Booking, Bill and related types
  exception/     RentalException and its subclasses
  repository/    Repository interface and InMemoryRepository
  service/       Availability, Booking, Rental, Billing and Waitlist services
  service/charge/  ChargePolicy with late fee, fuel and excess km policies
  data/          SampleData
  ui/            ConsoleApp and InputHelper
```

## Core Flows

**Flow 1 - Search and book (FR2, FR3)**
- Search available vehicles for a period and city, sorted cheapest first.
- Vehicles that are booked, inactive or under a maintenance block are excluded.
- A customer must upload licence details before booking. The number must be 2 letters followed by 13 digits and the licence must not expire before the rental ends.
- If no vehicle is free, the customer can join a waitlist.

**Flow 2 - Pickup, return and billing (FR4, FR5, FR6)**
- Staff record pickup with odometer and fuel. The booking moves from CONFIRMED to ACTIVE.
- Staff record return with odometer, fuel, inspection notes and damage charge. The booking moves to COMPLETED.
- The bill shows the rental amount plus any extra charges.

## Extra Charge Rules

| Charge | Rule |
|--------|------|
| Late fee | 1.5 times the daily rate for each day returned after the booked end date |
| Fuel | Rs 10 for each percent of fuel below the level at pickup |
| Excess km | Rs 8 for each km above the free allowance (150 hatchback, 200 sedan, 250 SUV per day) |
| Damage | Amount entered by staff at return |

## Concepts Used

| Area | Where |
|------|-------|
| OOP and abstract classes | Vehicle with Hatchback, Sedan and Suv |
| Interfaces and polymorphism | ChargePolicy and its implementations |
| Exception handling | Checked exception hierarchy handled in the menu loop |
| Collections | ArrayDeque waitlist, LinkedHashMap stores, HashMap for pickups and returns |
| Comparable and Comparator | Vehicle ordering by rate, fleet listing by city |
| Generics | Repository of T and ID with InMemoryRepository |
| Streams and records | Search filtering, bills and value types |

## Menu

```
1. List fleet
2. Search available vehicles
3. Upload licence details
4. Book a vehicle
5. Record pickup
6. Record return and print bill
7. View bookings
8. View waitlist
0. Exit
```

Dates are entered as yyyy-mm-dd. Sample data has 9 vehicles in 3 branches and 4 customers. Customer 4 has no licence uploaded, and vehicle 3 is blocked for maintenance from 2027-03-10 to 2027-03-15.

## Commit and Tag

```
day-12: assessment-1
v1.0-core-java
```
