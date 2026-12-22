import customExceptions.CarNotPresentException;
import customExceptions.IlligalDateException;
import customExceptions.RecordNotPresentException;
import model.Car;
import model.ParkingRecord;
import simulation.ParkingSimulation;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParkingRunner {
    public static void main(String[] args) throws IlligalDateException, RecordNotPresentException, CarNotPresentException {
        ParkingSimulation simulation = new ParkingSimulation();
        simulation.startSimulation();
        line();
        System.out.println("cars list");
        simulation.getCars().forEach(System.out::println);
        line();
        System.out.println("parked cars list");
        line();
        simulation.getParkingLot().getParkedCars().forEach(System.out::println);
        line();
        System.out.println("total revenue: " + simulation.getLog().getTotalRevenue());
        System.out.printf("cars still in parking lot at the end of simulation: %s%n", simulation.getParkingLot().getParkedCars().size());
        System.out.printf("cars outside parking lot at the end of simulation: %s%n", simulation.getCars().size());

        List<Car> allCars = new ArrayList<>(simulation.getCars());
        allCars.addAll(simulation.getParkingLot().getParkedCars());

        line();
        System.out.println("every car parking records");
        for (Car car : allCars) {
            System.out.println(car);
            if (simulation.getLog().getCarParkingRecords(car).isEmpty()) {
                System.out.println("the car never parked");
                line();
                continue;
            }
            simulation.getLog().getCarParkingRecords(car).forEach(System.out::println);
            System.out.printf("the car %s total bill: %s%n", car, getTotalCarBill(car, simulation));
            System.out.printf("the car %s total time at parking lot: %s%n", car, getTotalParkedTime(car, simulation));
            logIfCarStillParked(car, simulation);
            line();
        }

    }

    private static  BigDecimal getTotalCarBill(Car car, ParkingSimulation simulation) {
        return simulation.getLog().getCarParkingRecords(car)
                .stream()
                .filter(ParkingRecord::isComplete)
                .map(ParkingRecord::getBill)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String getTotalParkedTime(Car car, ParkingSimulation simulation) {
        Duration totalDuration = simulation.getLog().getCarParkingRecords(car)
                .stream()
                .filter(ParkingRecord::isComplete)
                .map(ParkingRecord::getDuration)
                .reduce(Duration.ZERO, Duration::plus);

        return String.format("%dh. %dm. %ds.",
                totalDuration.toHours(),
                totalDuration.toMinutesPart(),
                totalDuration.toSecondsPart());
    }

    private static void logIfCarStillParked(Car car, ParkingSimulation simulation) {
        Optional<ParkingRecord> incompleteRecord = simulation.getLog().getCarParkingRecords(car).stream().filter(parkingRecord -> !parkingRecord.isComplete()).findFirst();
        if (incompleteRecord.isPresent()) {
            System.out.printf("the car %s is still parked at the end of simulation. Ongoing parking record arrival time: %s%n", car, incompleteRecord.get().getArrivalTime());
        } else {
            System.out.printf("the car %s is outside the parking lot at the end of simulation.%n", car);
        }
    }

    private static void line() {
        System.out.println("*".repeat(42));
    }

}