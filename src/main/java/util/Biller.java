package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class Biller {
    private Biller() {
    }

    public static BigDecimal calculateBill(LocalDateTime entryTime, LocalDateTime exitTime)  {
        // short stays are free
        if (Duration.between(entryTime, exitTime).toMinutes() <= Constants.FREE_STAY_MINUTES) {
            return BigDecimal.valueOf(0.0).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalCost = BigDecimal.ZERO;

        // arriving at 15:57 is charged for the 15:55-16:00 slot, unless it's free time
        if (entryTime.getMinute() % 5 != 0 && isPaidTime(entryTime)) {
            totalCost = totalCost.add(Constants.FIVE_MINUTES_COST);
        }

        LocalDateTime currentMinute = entryTime;
        while (currentMinute.isBefore(exitTime)) {
            if (isPaidTime(currentMinute) && currentMinute.getMinute() % 5 == 0) {
                totalCost = totalCost.add(Constants.FIVE_MINUTES_COST);
            }
            currentMinute = currentMinute.plusMinutes(1);
        }

        return totalCost.setScale(2, RoundingMode.HALF_UP); // rounding up to 2 digits after floating point
    }

    private static boolean isPaidTime(LocalDateTime time) {
        return time.getHour() >= Constants.PAID_TIME_START_HOUR && time.getHour() < Constants.PAID_TIME_END_HOUR;
    }

}