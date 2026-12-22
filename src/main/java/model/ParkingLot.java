package model;

import lombok.Getter;
import util.ConsoleColors;
import util.Constants;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class ParkingLot {
    final private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    final private List<Car> parkedCars = new ArrayList<>(Constants.PARKING_LOT_CAPACITY);


    public boolean arrive(Car car, LocalDateTime currentTime) {
        if (parkedCars.size() == Constants.PARKING_LOT_CAPACITY) {
//            System.out.println(ConsoleColors.ANSI_RED + "The parking lot is full - it is impossible to park the car" + ConsoleColors.ANSI_RESET);
            System.out.printf("%s not possible to park the %s, parking lot is full %s%n", ConsoleColors.ANSI_RED, car, ConsoleColors.ANSI_RESET);
            return false;
        }
        parkedCars.add(car);
        System.out.println(
                ConsoleColors.ANSI_GREEN_BACKGROUND + currentTime.format(timeFormatter) + ": car " + car.getRegNumber() + " arrives to the parkingLot. " +
                        "Cars parked: " + parkedCars.size()  + ConsoleColors.ANSI_RESET);
        return true;
    }

    public Car leave(LocalDateTime currentTime) {
        if (parkedCars.isEmpty()) {
            System.out.println(ConsoleColors.ANSI_RED + "call for car leaves method but the parking lot is empty" + ConsoleColors.ANSI_RESET);
            return null;
        }
        Car car = parkedCars.get(Constants.RANDOM.nextInt(parkedCars.size()));
        parkedCars.remove(car);
        System.out.println(ConsoleColors.ANSI_CYAN_BACKGROUND + currentTime.format(timeFormatter) + ": car " + car.getRegNumber() + " leaves the parkingLot. " +
                "Cars parked: " + parkedCars.size()  + ConsoleColors.ANSI_RESET);
        return car;
    }

}
