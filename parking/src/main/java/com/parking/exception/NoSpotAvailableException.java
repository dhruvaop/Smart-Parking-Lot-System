package com.parking.exception;

public class NoSpotAvailableException extends ParkingException {
    public NoSpotAvailableException(String vehicleType) {
        super("No available spot for vehicle type: " + vehicleType);
    }
}
