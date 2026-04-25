package com.parking.strategy;

import com.parking.model.ParkingRate;
import com.parking.model.Ticket;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;


public class StandardFeeCalculationStrategy implements FeeCalculationStrategy {

    private final RateProvider rateProvider;

    public StandardFeeCalculationStrategy(RateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    @Override
    public BigDecimal calculate(Ticket ticket) {
        Instant entry = ticket.getEntryTime();
        Instant exit  = ticket.getExitTime() != null
                        ? ticket.getExitTime()
                        : Instant.now();

        long totalMinutes = Duration.between(entry, exit).toMinutes();
        totalMinutes = Math.max(totalMinutes, 1);   // minimum 1 minute → still pays base fee

        long hoursCharged = (long) Math.ceil(totalMinutes / 60.0);
        long daysCharged  = (long) Math.ceil(hoursCharged / 24.0);

        ParkingRate rate = rateProvider.getRateFor(ticket.getVehicle().getVehicleType());

        BigDecimal raw = rate.getBaseFee()
                .add(rate.getHourlyRate()
                        .multiply(BigDecimal.valueOf(Math.max(0, hoursCharged - 1))));

        BigDecimal cap = rate.getDailyCap()
                .multiply(BigDecimal.valueOf(daysCharged));

        return raw.min(cap).setScale(2, RoundingMode.HALF_UP);
    }
}
