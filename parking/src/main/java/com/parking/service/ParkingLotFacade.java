package com.parking.service;

import com.parking.model.Payment;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.repository.InMemoryPaymentStore;
import com.parking.repository.InMemoryTicketStore;
import com.parking.repository.PaymentStore;
import com.parking.repository.TicketStore;
import com.parking.strategy.*;
import com.parking.model.ParkingSpot;

import java.math.BigDecimal;
import java.util.List;


public class ParkingLotFacade {

    private final EntryService        entryService;
    private final ExitService         exitService;
    private final AvailabilityTracker availabilityTracker;
    private final PaymentStore        paymentStore;

    public ParkingLotFacade(List<ParkingSpot> allSpots) {
        // ── Build concrete implementations ────────────────────────────────
        SpotAllocationStrategy allocationStrategy =
                new NearestFloorAllocationStrategy(allSpots);

        RateProvider rateProvider   = new DefaultRateProvider();
        FeeCalculationStrategy feeStrategy =
                new StandardFeeCalculationStrategy(rateProvider);

        TicketStore  ticketStore  = new InMemoryTicketStore();
        PaymentStore paymentStore = new InMemoryPaymentStore();

        this.availabilityTracker = new InMemoryAvailabilityTracker(allSpots);
        this.paymentStore        = paymentStore;

        // ── Wire services with interfaces only ────────────────────────────
        this.entryService = new EntryService(
                allocationStrategy, ticketStore, availabilityTracker);

        this.exitService  = new ExitService(
                ticketStore, paymentStore, feeStrategy,
                allocationStrategy, availabilityTracker);
    }

    // ── Public API ────────────────────────────────────────────────────────

    /** Check a vehicle in. Returns the issued ticket. */
    public Ticket checkIn(Vehicle vehicle) {
        return entryService.checkIn(vehicle);
    }

    /** Check a vehicle out by ticket ID. Returns the payment record. */
    public Payment checkOut(String ticketId, Payment.Method method) {
        return exitService.checkOut(ticketId, method);
    }

    /** Check a vehicle out by license plate. Returns the payment record. */
    public Payment checkOutByPlate(String licensePlate, Payment.Method method) {
        return exitService.checkOutByPlate(licensePlate, method);
    }

    /** Print real-time availability to stdout. */
    public void printAvailability() {
        availabilityTracker.printSummary();
    }

    /** Total revenue collected so far. */
    public BigDecimal totalRevenue() {
        return paymentStore.totalRevenue();
    }
}
