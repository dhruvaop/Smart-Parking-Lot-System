package com.parking.exception;

import com.parking.enums.TicketStatus;

public class InvalidTicketStateException extends ParkingException {
    public InvalidTicketStateException(String ticketId, TicketStatus current) {
        super(String.format(
                "Cannot transition ticket %s — current status is %s", ticketId, current));
    }
}
