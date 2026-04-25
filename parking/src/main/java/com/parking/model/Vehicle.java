package com.parking.model;

import com.parking.enums.VehicleType;

import java.time.Instant;
import java.util.UUID;

public class Vehicle {

    private final String      vehicleId;
    private final String      licensePlate;
    private final VehicleType vehicleType;
    private final String      ownerName;
    private final Instant     registeredAt;

    public Vehicle(String licensePlate, VehicleType vehicleType, String ownerName) {
        this.vehicleId    = UUID.randomUUID().toString();
        this.licensePlate = licensePlate;
        this.vehicleType  = vehicleType;
        this.ownerName    = ownerName;
        this.registeredAt = Instant.now();
    }

    public String      getVehicleId()    { return vehicleId; }
    public String      getLicensePlate() { return licensePlate; }
    public VehicleType getVehicleType()  { return vehicleType; }
    public String      getOwnerName()    { return ownerName; }
    public Instant     getRegisteredAt() { return registeredAt; }

    @Override
    public String toString() {
        return String.format("Vehicle[plate=%s, type=%s, owner=%s]",
                licensePlate, vehicleType, ownerName);
    }
}
