# Day 40 - JUnit 5

Unit tests for a `FeeCalculator` and the car rental Strategy implementations (`ChargePolicy`) and core `Booking` rules using JUnit 5.

## Structure

- `junit5-lab/pom.xml` — Standalone Maven project configured with Java 17, JUnit Jupiter 5.10.3, and Maven Surefire 3.3.1.
- `junit5-lab/src/main/java/com/dharan/fees/FeeCalculator.java` — Rental fee and late fee calculator with duration and loyalty discounts and input validation.
- `junit5-lab/src/main/java/com/dharan/rental/` — `ChargePolicy` strategy interface, `ExcessKmPolicy`, `FuelPolicy`, `LateFeePolicy`, and supporting domain models copied from `Day 12/car-rental-core`.
- `junit5-lab/src/test/java/com/dharan/fees/FeeCalculatorTest.java` — Covers normal cases, boundaries, and exceptions using Arrange-Act-Assert, `@BeforeAll`, `@BeforeEach`, `@AfterEach`, `@DisplayName`, `assertEquals`, `assertThrows`, `assertAll`, `@CsvSource` (10 cases), and `@MethodSource`.
- `junit5-lab/src/test/java/com/dharan/rental/service/charge/ChargePolicyTest.java` — Strategy tests for `ExcessKmPolicy`, `FuelPolicy`, and `LateFeePolicy` including exact boundary values.
- `junit5-lab/src/test/java/com/dharan/rental/model/BookingRulesTest.java` — Core business rule tests for `Booking.days()`, `Booking.overlaps(...)`, and `ExtraCharge` rounding.

## Running

```bash
cd junit5-lab
mvn test
```
