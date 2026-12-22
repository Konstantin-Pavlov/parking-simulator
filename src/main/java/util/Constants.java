package util;

import java.math.BigDecimal;
import java.util.Random;

public final class Constants {
    public static final Random RANDOM = new Random();

    // simulation
    public static final int TOTAL_CARS_NUMBER = 50;
    public static final int PARKING_LOT_CAPACITY = 25;
    public static final int SIMULATION_DAYS = 360;
    public static final int SIMULATION_STEP_MINUTES = 5;
    public static final int ARRIVAL_CHANCE_PERCENT = 3;
    public static final int DEPARTURE_CHANCE_PERCENT = 3;

    // billing
    public static final BigDecimal FIVE_MINUTES_COST = BigDecimal.valueOf(0.10);
    public static final int FREE_STAY_MINUTES = 30;
    public static final int PAID_TIME_START_HOUR = 9;
    public static final int PAID_TIME_END_HOUR = 21;

    private Constants() {
    }

}