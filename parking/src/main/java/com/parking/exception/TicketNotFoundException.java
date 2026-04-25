package com.parking.exception;

public class TicketNotFoundException extends ParkingException {
    public TicketNotFoundException(String identifier) {
        super("Ticket not found: " + identifier);
    }
}
