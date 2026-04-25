package com.parking.strategy;

import com.parking.enums.VehicleType;
import com.parking.model.ParkingRate;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;


public class DefaultRateProvider implements RateProvider {

    private final Map<VehicleType, ParkingRate> rates = new EnumMap<>(VehicleType.class);

    public DefaultRateProvider() {
        rates.put(VehicleType.MOTORCYCLE,
                new ParkingRate(VehicleType.MOTORCYCLE,
                        new BigDecimal("20"),
                        new BigDecimal("15"),
                        new BigDecimal("200")));

        rates.put(VehicleType.CAR,
                new ParkingRate(VehicleType.CAR,
                        new BigDecimal("40"),
                        new BigDecimal("30"),
                        new BigDecimal("400")));

        rates.put(VehicleType.BUS,
                new ParkingRate(VehicleType.BUS,
                        new BigDecimal("80"),
                        new BigDecimal("60"),
                        new BigDecimal("800")));
    }

    @Override
    public ParkingRate getRateFor(VehicleType vehicleType) {
        ParkingRate rate = rates.get(vehicleType);
        if (rate == null) {
            throw new IllegalArgumentException(
                    "No rate configured for vehicle type: " + vehicleType);
        }
        return rate;
    }
}
