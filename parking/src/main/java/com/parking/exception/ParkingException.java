package com.parking.exception;

/** Base unchecked exception for all parking domain errors. */
public class ParkingException extends RuntimeException {
    public ParkingException(String message) {
        super(message);
    }
}
