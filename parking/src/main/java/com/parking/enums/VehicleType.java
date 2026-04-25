package com.parking.enums;



public enum VehicleType {

    MOTORCYCLE(SpotType.SMALL),
    CAR       (SpotType.MEDIUM),
    BUS       (SpotType.LARGE);

    private final SpotType requiredSpotType;

    VehicleType(SpotType requiredSpotType) {
        this.requiredSpotType = requiredSpotType;
    }

    /** Minimum spot size this vehicle needs. */
    public SpotType getRequiredSpotType() {
        return requiredSpotType;
    }
}
