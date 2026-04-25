package com.parking.strategy;

import com.parking.enums.VehicleType;
import com.parking.model.ParkingSpot;

/**
 * Tracks real-time spot availability.
 *
 * ISP: Deliberately separated from SpotAllocationStrategy.
 *      EntryService / ExitService only need allocate/release.
 *      A reporting dashboard only needs availableCount/printSummary.
 *      No class is forced to implement methods it doesn't need.
 *
 * DIP: Callers depend on this interface — concrete impl is injected.
 */
public interface AvailabilityTracker {

    /** Called when a spot is occupied after successful allocation. */
    void onSpotOccupied(ParkingSpot spot);

    /** Called when a spot is freed after a vehicle exits. */
    void onSpotReleased(ParkingSpot spot);

    /**
     * Returns the count of spots that can accommodate the given vehicle type
     * (includes larger spots when smaller ones are needed).
     */
    int availableCount(VehicleType vehicleType);

    /** Prints a human-readable availability summary to stdout. */
    void printSummary();
}
