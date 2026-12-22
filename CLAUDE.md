# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Maven project, Java 21 (required: `List.getLast()` is used), JUnit 4, Lombok. No wrapper, linter or exec/jar plugin is configured.

```
mvn compile
mvn test
mvn test -Dtest=BillerTests          # one class
mvn test "-Dtest=BillerTests#test0"  # one method
java -cp target/classes ParkingRunner   # run the simulation (after mvn compile)
```

Name test classes `*Tests` or `*Test` so Surefire picks them up. Tests live in the default package, not alongside the packages they cover.

## Architecture

`ParkingRunner` (default package) builds a `ParkingSimulation`, runs it, and prints the resulting cars, revenue and per-car records and totals.

- **Simulation loop** (`simulation/ParkingSimulation`): steps simulated time in 5-minute ticks over 360 days starting from now. Each tick has an independent 3% chance of an arrival and of a departure. Cars move between `ParkingSimulation.cars` (driving) and `ParkingLot.parkedCars`. These settings, the billing values and the shared `Random` are in `util/Constants`; the `Random` is unseeded, so output differs on every run.
- **`model/ParkingLot`** enforces capacity and picks the car that leaves at random. `arrive` returns false when the lot is full and `leave` returns null when it is empty; the simulation must then skip the remaining steps.
- **Every arrival or departure updates three things that must stay in sync**: the two car lists, the car's own state (`car.park()` / `car.leave()`), and the log (`log.checkIn` / `log.checkOut`). `ParkingSimulation` coordinates them; `ParkingLot` changes only its own list.
- **Car state** is a State pattern: `Car` delegates to a `CarState` (`carStates/OnRoute`, `carStates/OnPark`), and the states perform the transition by calling `car.setState(...)`. Invalid transitions throw `IlligalCarStateException`, which `Car` catches and prints, so callers never see it. `Car.setState` switches on the state's simple class name to set `stateMessage`; adding or renaming a state means updating that switch.
- **Billing chain**: `ParkingLog.checkOut` closes the car's most recent `ParkingRecord`, which creates a `Check`, whose constructor calls `Biller.calculateBill`. The log then adds the bill to total revenue.
- **Open records**: until checkout, a record's `check`, `bill` and `departureTime` are null and `getDuration()` throws. Cars still parked when the simulation ends have such a record, so filter on `ParkingRecord::isComplete` before aggregating.
- `ParkingLog` keys records by `Car`, whose equality is based only on `regNumber`. `getCarParkingRecords` returns an empty list for a car that has never parked.

### Billing rules (`util/Biller`)

Stays of 30 minutes or less are free; otherwise 0.10 per started 5-minute clock interval (arriving at 15:57 pays for 15:55-16:00). Intervals within 21:00-09:00 are free, whenever the car arrived.

## Gotchas

- The README is partly aspirational: the `com.yourcompany.parking` packages, the listed test classes, and the public `carArrival`/`carDeparture` methods do not exist. The simulation's entry point is `startSimulation()`.
- The `Illigal*` spelling in exception names is used throughout; match it when referencing them.
- `CarStateTests` asserts exact console text including the `ConsoleColors` codes, so changing the messages in `carStates` breaks tests.
- `.gitignore` excludes `*.xml`; `pom.xml` is already tracked, but any new XML file needs `git add -f`.
