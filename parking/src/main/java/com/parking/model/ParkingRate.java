package com.parking.model;

import com.parking.enums.VehicleType;

import java.math.BigDecimal;


public class ParkingRate {

    private final VehicleType vehicleType;
    private final BigDecimal  baseFee;      // charged for the first started hour
    private final BigDecimal  hourlyRate;   // per additional started hour
    private final BigDecimal  dailyCap;     // maximum charge per 24-hour period

    public ParkingRate(VehicleType vehicleType,
                       BigDecimal baseFee,
                       BigDecimal hourlyRate,
                       BigDecimal dailyCap) {
        this.vehicleType = vehicleType;
        this.baseFee     = baseFee;
        this.hourlyRate  = hourlyRate;
        this.dailyCap    = dailyCap;
    }

    public VehicleType getVehicleType() { return vehicleType; }
    public BigDecimal  getBaseFee()     { return baseFee; }
    public BigDecimal  getHourlyRate()  { return hourlyRate; }
    public BigDecimal  getDailyCap()    { return dailyCap; }

    @Override
    public String toString() {
        return String.format("Rate[type=%s, base=%.2f, hourly=%.2f, dailyCap=%.2f]",
                vehicleType, baseFee, hourlyRate, dailyCap);
    }
}
