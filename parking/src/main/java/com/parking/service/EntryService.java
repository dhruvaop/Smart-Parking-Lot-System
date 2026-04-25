package com.parking.service;

import com.parking.model.ParkingSpot;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.repository.TicketStore;
import com.parking.strategy.AvailabilityTracker;
import com.parking.strategy.SpotAllocationStrategy;


public class EntryService {

    private final SpotAllocationStrategy allocationStrategy;
    private final TicketStore            ticketStore;
    private final AvailabilityTracker    availabilityTracker;

    public EntryService(SpotAllocationStrategy allocationStrategy,
                        TicketStore ticketStore,
                        AvailabilityTracker availabilityTracker) {
        this.allocationStrategy  = allocationStrategy;
        this.ticketStore         = ticketStore;
        this.availabilityTracker = availabilityTracker;
    }

    /**
     * Checks a vehicle in and returns its parking ticket.
     *
     * @throws com.parking.exception.NoSpotAvailableException if lot is full
     */
    public Ticket checkIn(Vehicle vehicle) {
        // 1. Allocate the best available spot (throws if none)
        ParkingSpot spot = allocationStrategy.allocate(vehicle.getVehicleType());

        // 2. Create and persist the ticket
        Ticket ticket = new Ticket(vehicle, spot);
        ticketStore.save(ticket);

        // 3. Update real-time availability snapshot
        availabilityTracker.onSpotOccupied(spot);

        System.out.printf("[CHECK-IN ] plate=%-10s  spot=floor%d-%s  ticket=%s%n",
                vehicle.getLicensePlate(),
                spot.getFloorNumber(),
                spot.getSpotNumber(),
                ticket.getTicketId());

        return ticket;
    }
}
