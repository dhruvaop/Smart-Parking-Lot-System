package com.parking.strategy;

import com.parking.enums.VehicleType;
import com.parking.model.ParkingSpot;


public interface SpotAllocationStrategy {

    /**
     * Allocates and occupies the best available spot for the vehicle type.
     *
     * @throws com.parking.exception.NoSpotAvailableException if no spot is free
     */
    ParkingSpot allocate(VehicleType vehicleType);

    /**
     * Releases a previously allocated spot back to the available pool.
     */
    void release(ParkingSpot spot);
}
