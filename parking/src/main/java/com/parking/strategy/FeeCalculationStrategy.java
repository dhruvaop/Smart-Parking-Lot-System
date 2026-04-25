package com.parking.strategy;

import com.parking.model.Ticket;

import java.math.BigDecimal;


public interface FeeCalculationStrategy {

    /**
     * Calculates the parking fee for the given ticket.
     * Uses {@code exitTime} if set; otherwise calculates to now.
     *
     * @return non-negative fee amount, never null
     */
    BigDecimal calculate(Ticket ticket);
}
