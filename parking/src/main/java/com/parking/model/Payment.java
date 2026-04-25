package com.parking.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


public class Payment {

    public enum Method { CASH, CARD, UPI }

    private final String     paymentId;
    private final String     ticketId;
    private final BigDecimal amountDue;
    private final BigDecimal amountPaid;
    private final Method     method;
    private final Instant    paidAt;

    public Payment(String ticketId,
                   BigDecimal amountDue,
                   BigDecimal amountPaid,
                   Method method) {
        this.paymentId  = UUID.randomUUID().toString();
        this.ticketId   = ticketId;
        this.amountDue  = amountDue;
        this.amountPaid = amountPaid;
        this.method     = method;
        this.paidAt     = Instant.now();
    }

    public String     getPaymentId()  { return paymentId; }
    public String     getTicketId()   { return ticketId; }
    public BigDecimal getAmountDue()  { return amountDue; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public Method     getMethod()     { return method; }
    public Instant    getPaidAt()     { return paidAt; }

    @Override
    public String toString() {
        return String.format(
                "Payment[id=%s, ticket=%s, due=%.2f, paid=%.2f, method=%s, at=%s]",
                paymentId, ticketId, amountDue, amountPaid, method, paidAt);
    }
}
