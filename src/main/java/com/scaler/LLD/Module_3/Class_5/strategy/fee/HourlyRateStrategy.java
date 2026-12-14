package com.scaler.LLD.Module_3.Class_5.strategy.fee;

import com.scaler.LLD.Module_3.Class_5.model.Token;
import com.scaler.LLD.Module_3.Class_5.model.enums.VehicleType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

/**
 * A rate per vehicle type for every STARTED hour: 2h 10m is charged as 3 hours, and even a few
 * minutes count as 1 hour. A vehicle type without a rate is an error, never free parking.
 */
public class HourlyRateStrategy implements FeeCalculationStrategy {
    private final Map<VehicleType, Integer> ratePerHour;

    public HourlyRateStrategy(Map<VehicleType, Integer> ratePerHour) {
        this.ratePerHour = new EnumMap<>(ratePerHour);
    }

    @Override
    public int calculateFee(Token token, LocalDateTime exitTime) {
        VehicleType type = token.getAssignedVehicle().getVehicleType();
        Integer rate = ratePerHour.get(type);
        if (rate == null) {
            throw new IllegalStateException("no hourly rate configured for " + type);
        }
        long minutes = Duration.between(token.getEntryTime(), exitTime).toMinutes();
        long startedHours = Math.max(1, (minutes + 59) / 60);
        return Math.toIntExact(startedHours * rate);
    }
}
