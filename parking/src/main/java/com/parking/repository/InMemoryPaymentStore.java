package com.parking.repository;

import com.parking.model.Payment;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class InMemoryPaymentStore implements PaymentStore {

    private final Map<String, Payment> store = new ConcurrentHashMap<>();

    @Override
    public void save(Payment payment) {
        store.put(payment.getPaymentId(), payment);
    }

    @Override
    public Collection<Payment> findAll() {
        return Collections.unmodifiableCollection(store.values());
    }

    @Override
    public BigDecimal totalRevenue() {
        return store.values().stream()
                .map(Payment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
