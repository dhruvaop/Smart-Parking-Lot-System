package com.parking.repository;

import com.parking.model.Ticket;

import java.util.Collection;


public interface TicketStore {

    void save(Ticket ticket);

    /** @throws com.parking.exception.TicketNotFoundException if not found */
    Ticket findById(String ticketId);

    /** @throws com.parking.exception.TicketNotFoundException if no active ticket exists for this plate */
    Ticket findActiveByPlate(String licensePlate);

    Collection<Ticket> findAll();

    long activeCount();
}
