package com.parking.service;

import com.parking.model.Payment;
import com.parking.model.Ticket;
import com.parking.repository.PaymentStore;
import com.parking.repository.TicketStore;
import com.parking.strategy.AvailabilityTracker;
import com.parking.strategy.FeeCalculationStrategy;
import com.parking.strategy.SpotAllocationStrategy;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Orchestrates vehicle check-out.
 *
 * SRP: Only responsible for the check-out workflow.
 *
 * DIP: Every collaborator is injected as an interface — FeeCalculationStrategy,
 *      SpotAllocationStrategy, TicketStore, PaymentStore, AvailabilityTracker.
 *      Swapping any implementation requires zero changes here.
 *
 * OCP: Post-checkout steps (receipts, loyalty points) can be added by
 *      wrapping or decorating this class — not by modifying it.
 */
public class ExitService {

    private final TicketStore            ticketStore;
    private final PaymentStore           paymentStore;
    private final FeeCalculationStrategy feeStrategy;
    private final SpotAllocationStrategy allocationStrategy;
    private final AvailabilityTracker    availabilityTracker;

    public ExitService(TicketStore ticketStore,
                       PaymentStore paymentStore,
                       FeeCalculationStrategy feeStrategy,
                       SpotAllocationStrategy allocationStrategy,
                       AvailabilityTracker availabilityTracker) {
        this.ticketStore         = ticketStore;
        this.paymentStore        = paymentStore;
        this.feeStrategy         = feeStrategy;
        this.allocationStrategy  = allocationStrategy;
        this.availabilityTracker = availabilityTracker;
    }

    /**
     * Checks a vehicle out by ticket ID.
     *
     * @param ticketId the ticket issued at entry
     * @param method   payment method chosen by the driver
     * @return         the completed Payment record
     * @throws com.parking.exception.TicketNotFoundException      if ticket not found
     * @throws com.parking.exception.InvalidTicketStateException  if already closed
     */
    public Payment checkOut(String ticketId, Payment.Method method) {
        // 1. Fetch and close the ticket (records exit timestamp)
        Ticket ticket = ticketStore.findById(ticketId);
        ticket.closeTicket();

        // 2. Calculate fee via the injected strategy
        BigDecimal fee = feeStrategy.calculate(ticket);

        // 3. Record payment (assume full payment for this implementation)
        Payment payment = new Payment(ticketId, fee, fee, method);
        paymentStore.save(payment);

        // 4. Release the spot and update availability
        allocationStrategy.release(ticket.getSpot());
        availabilityTracker.onSpotReleased(ticket.getSpot());

        System.out.printf(
                "[CHECK-OUT] plate=%-10s  duration=%-10s  fee=₹%-8.2f  method=%s%n",
                ticket.getVehicle().getLicensePlate(),
                formatDuration(ticket),
                fee,
                method);

        return payment;
    }

    /**
     * Convenience overload: look up by license plate instead of ticket ID.
     */
    public Payment checkOutByPlate(String licensePlate, Payment.Method method) {
        Ticket ticket = ticketStore.findActiveByPlate(licensePlate);
        return checkOut(ticket.getTicketId(), method);
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private String formatDuration(Ticket ticket) {
        Duration d = Duration.between(ticket.getEntryTime(), ticket.getExitTime());
        long hrs  = d.toHours();
        long mins = d.toMinutesPart();
        long secs = d.toSecondsPart();
        if (hrs > 0) return String.format("%dh %dm", hrs, mins);
        if (mins > 0) return String.format("%dm %ds", mins, secs);
        return String.format("%ds", secs);
    }
}
