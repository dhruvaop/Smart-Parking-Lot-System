package com.parking.strategy;

import com.parking.enums.VehicleType;
import com.parking.model.ParkingRate;

public interface RateProvider {

    /** Returns the applicable {@link ParkingRate} for the given vehicle type. */
    ParkingRate getRateFor(VehicleType vehicleType);
}
