# Parking Simulator

A Java console application that simulates a parking lot. Cars arrive and leave at random over 360 simulated days. Every visit is recorded and billed, and a report is printed at the end.

## Requirements

- Java 21
- Maven

## Build and run

```
mvn compile
java -cp target/classes ParkingRunner
```

Each run gives different results, because arrivals and departures are random.

## Tests

```
mvn test
```

- `BillerTests` - billing rules
- `CarStateTests` - car state changes and their messages

## How it works

1. The simulation starts at the current time and moves forward in 5-minute steps.
2. At each step there is a 3% chance that a random car arrives and a separate 3% chance that a random parked car leaves.
3. If the lot is full, the arriving car is turned away.
4. When a car leaves, its parking record is closed, the bill is calculated and added to the total revenue.
5. At the end, `ParkingRunner` prints the total revenue and, for each car, its parking records, total bill and total parking time.

Cars that are still parked at the end have an unfinished record without a bill, so they are not included in the totals.

## Billing rules

- Stays of 30 minutes or less are free.
- Longer stays cost 0.10 for each started 5-minute slot of the clock. Arriving at 15:57 pays for the whole 15:55-16:00 slot.
- Time between 21:00 and 09:00 is free.

| Arrival | Departure | Bill |
|---|---|---|
| 22:00 | 10:15 the next day | 1.50 |
| 06:10 | 07:15 | 0.00 |

## Settings

The settings are in `util/Constants.java`:

| Constant | Value | Meaning |
|---|---|---|
| `TOTAL_CARS_NUMBER` | 50 | number of cars |
| `PARKING_LOT_CAPACITY` | 25 | parking spaces |
| `SIMULATION_DAYS` | 360 | length of the simulation |
| `SIMULATION_STEP_MINUTES` | 5 | length of one step |
| `ARRIVAL_CHANCE_PERCENT` | 3 | chance of an arrival at each step |
| `DEPARTURE_CHANCE_PERCENT` | 3 | chance of a departure at each step |
| `FIVE_MINUTES_COST` | 0.10 | price of a 5-minute slot |
| `FREE_STAY_MINUTES` | 30 | longest free stay |
| `PAID_TIME_START_HOUR` | 9 | paid time starts |
| `PAID_TIME_END_HOUR` | 21 | paid time ends |

`BillerTests` checks exact amounts, so update it if you change the billing values.

## Project structure

```
src/main/java
|-- ParkingRunner.java      entry point, prints the report
|-- simulation
|   `-- ParkingSimulation   runs the steps, moves cars in and out
|-- model
|   |-- Car                 registration number and current state
|   |-- ParkingLot          parked cars and capacity
|   |-- ParkingLog          records of all cars, total revenue
|   |-- ParkingRecord       one visit: arrival, departure, bill
|   `-- Check               bill with a unique id
|-- interfaces
|   `-- CarState            what a car can do in each state
|-- carStates
|   |-- OnRoute             the car is driving
|   `-- OnPark              the car is parked
|-- util
|   |-- Biller              calculates the bill
|   |-- Constants           settings
|   |-- CarRegNumberGenerator   unique registration numbers
|   `-- ConsoleColors       console colors
`-- customExceptions
src/test/java
|-- BillerTests
`-- CarStateTests
```

`Car` uses the State pattern: a driving car can only park, and a parked car can only leave.
