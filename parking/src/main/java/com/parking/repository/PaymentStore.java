package com.parking.repository;

import com.parking.model.Payment;

import java.math.BigDecimal;
import java.util.Collection;


public interface PaymentStore {

    void save(Payment payment);

    Collection<Payment> findAll();

    BigDecimal totalRevenue();
}
