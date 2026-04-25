package com.parking.model;

import com.parking.enums.TicketStatus;
import com.parking.exception.InvalidTicketStateException;

import java.time.Instant;
import java.util.UUID;


public class Ticket {

    private final String       ticketId;
    private final Vehicle      vehicle;
    private final ParkingSpot  spot;
    private final Instant      entryTime;
    private Instant            exitTime;
    private TicketStatus       status;

    public Ticket(Vehicle vehicle, ParkingSpot spot) {
        this.ticketId  = UUID.randomUUID().toString();
        this.vehicle   = vehicle;
        this.spot      = spot;
        this.entryTime = Instant.now();
        this.status    = TicketStatus.ACTIVE;
    }

    /** Closes the ticket and records exit time. */
    public void closeTicket() {
        if (status != TicketStatus.ACTIVE) {
            throw new InvalidTicketStateException(ticketId, status);
        }
        this.exitTime = Instant.now();
        this.status   = TicketStatus.COMPLETED;
    }

    /** Cancels the ticket (e.g. on entry error). */
    public void cancel() {
        if (status != TicketStatus.ACTIVE) {
            throw new InvalidTicketStateException(ticketId, status);
        }
        this.exitTime = Instant.now();
        this.status   = TicketStatus.CANCELLED;
    }

    public String       getTicketId()  { return ticketId; }
    public Vehicle      getVehicle()   { return vehicle; }
    public ParkingSpot  getSpot()      { return spot; }
    public Instant      getEntryTime() { return entryTime; }
    public Instant      getExitTime()  { return exitTime; }
    public TicketStatus getStatus()    { return status; }

    @Override
    public String toString() {
        return String.format(
                "Ticket[id=%s, plate=%s, floor=%d spot=%s, entry=%s, exit=%s, status=%s]",
                ticketId, vehicle.getLicensePlate(),
                spot.getFloorNumber(), spot.getSpotNumber(),
                entryTime, exitTime, status);
    }
}
