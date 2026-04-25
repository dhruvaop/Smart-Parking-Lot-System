package com.parking.repository;

import com.parking.enums.TicketStatus;
import com.parking.exception.TicketNotFoundException;
import com.parking.model.Ticket;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


public class InMemoryTicketStore implements TicketStore {

    private final Map<String, Ticket> store = new ConcurrentHashMap<>();

    @Override
    public void save(Ticket ticket) {
        store.put(ticket.getTicketId(), ticket);
    }

    @Override
    public Ticket findById(String ticketId) {
        return Optional.ofNullable(store.get(ticketId))
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
    }

    @Override
    public Ticket findActiveByPlate(String licensePlate) {
        return store.values().stream()
                .filter(t -> t.getVehicle().getLicensePlate().equals(licensePlate))
                .filter(t -> t.getStatus() == TicketStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new TicketNotFoundException("plate=" + licensePlate));
    }

    @Override
    public Collection<Ticket> findAll() {
        return Collections.unmodifiableCollection(store.values());
    }

    @Override
    public long activeCount() {
        return store.values().stream()
                .filter(t -> t.getStatus() == TicketStatus.ACTIVE)
                .count();
    }
}
