package simulation;

import customExceptions.CarNotPresentException;
import customExceptions.IlligalDateException;
import customExceptions.RecordNotPresentException;
import lombok.Getter;
import lombok.Setter;
import model.Car;
import model.ParkingLog;
import model.ParkingLot;
import util.CarRegNumberGenerator;
import util.ConsoleColors;
import util.Constants;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ParkingSimulation {
    private List<Car> cars;
    private final ParkingLot parkingLot;
    private final ParkingLog log;
    private final LocalDateTime start;

    public ParkingSimulation() {
        this.parkingLot = new ParkingLot();
        this.log = new ParkingLog();
        this.start = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        generateCars();
    }

    public void startSimulation() throws IlligalDateException, RecordNotPresentException, CarNotPresentException {
        LocalDateTime end = start.plusDays(Constants.SIMULATION_DAYS);
        for (LocalDateTime currentTime = start; currentTime.isBefore(end); currentTime = currentTime.plusMinutes(Constants.SIMULATION_STEP_MINUTES)) {

            // a car may arrive and park
            if (Constants.RANDOM.nextInt(100) < Constants.ARRIVAL_CHANCE_PERCENT) {
                carArrivesToTheParkingLot(currentTime);
            }

            // a car may leave the parking
            if (Constants.RANDOM.nextInt(100) < Constants.DEPARTURE_CHANCE_PERCENT) {
                carLeavesToTheParkingLot(currentTime);
            }

        }
    }

    private void generateCars() {
        cars = new ArrayList<>();
        for (int i = 0; i < Constants.TOTAL_CARS_NUMBER; i++) {
            cars.add(new Car(CarRegNumberGenerator.getNewRegNumber()));
        }
    }

    private void carArrivesToTheParkingLot(LocalDateTime currentTime) {
        if (cars.isEmpty()) {
            System.out.println(ConsoleColors.ANSI_RED + "call for carArrivesToTheParkingLot method but cars list is empty, all cars are parked in the parking" + ConsoleColors.ANSI_RESET);
            return;
        }
        Car car = cars.get(Constants.RANDOM.nextInt(cars.size()));
        if (parkingLot.arrive(car, currentTime)) {
            cars.remove(car);
            car.park();
            log.checkIn(car, currentTime);
            drawLine();
        }
    }

    private void carLeavesToTheParkingLot(LocalDateTime currentTime) throws IlligalDateException, RecordNotPresentException, CarNotPresentException {
        Car car = parkingLot.leave(currentTime);
        if (car != null) {
            cars.add(car);
            car.leave();
            log.checkOut(car, currentTime);
            drawLine();
        }
    }


    private void drawLine() {
        System.out.println(ConsoleColors.BLACK + "#".repeat(100) + ConsoleColors.RESET);
    }
}
