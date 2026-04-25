package com.parking.strategy;

import com.parking.enums.SpotType;
import com.parking.enums.VehicleType;
import com.parking.exception.NoSpotAvailableException;
import com.parking.model.ParkingSpot;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;


public class NearestFloorAllocationStrategy implements SpotAllocationStrategy {

    /** Spots grouped by floor, each list sorted by spotNumber ascending. */
    private final Map<Integer, List<ParkingSpot>> spotsByFloor;

    /** One lock per spot — indexed by spotId. */
    private final Map<String, ReentrantLock> spotLocks = new ConcurrentHashMap<>();

    public NearestFloorAllocationStrategy(List<ParkingSpot> allSpots) {
        spotsByFloor = new TreeMap<>();    // TreeMap keeps floors in ascending order
        for (ParkingSpot spot : allSpots) {
            spotsByFloor
                    .computeIfAbsent(spot.getFloorNumber(), k -> new ArrayList<>())
                    .add(spot);
            spotLocks.put(spot.getSpotId(), new ReentrantLock());
        }
        // Sort each floor by spot number so we always get the nearest spot
        spotsByFloor.values()
                .forEach(list -> list.sort(Comparator.comparing(ParkingSpot::getSpotNumber)));
    }

    @Override
    public ParkingSpot allocate(VehicleType vehicleType) {
        SpotType required = vehicleType.getRequiredSpotType();

        for (List<ParkingSpot> floorSpots : spotsByFloor.values()) {
            for (ParkingSpot spot : floorSpots) {

                // Fast volatile pre-check — avoids lock acquisition for obviously busy spots
                if (!spot.isAvailable() || !isCompatible(spot.getSpotType(), required)) {
                    continue;
                }

                ReentrantLock lock = spotLocks.get(spot.getSpotId());
                if (lock.tryLock()) {           // non-blocking — skip if another thread has it
                    try {
                        if (spot.isAvailable()) {  // double-check after acquiring lock (TOCTOU guard)
                            spot.occupy();
                            return spot;
                        }
                    } finally {
                        lock.unlock();
                    }
                }
                // Another thread grabbed it — continue to next spot
            }
        }
        throw new NoSpotAvailableException(vehicleType.name());
    }

    @Override
    public void release(ParkingSpot spot) {
        ReentrantLock lock = spotLocks.get(spot.getSpotId());
        lock.lock();
        try {
            spot.release();
        } finally {
            lock.unlock();
        }
    }

    // ── private helpers ───────────────────────────────────────────────────

    /**
     * A spot is compatible if its size is >= the required size.
     * SMALL(0) < MEDIUM(1) < LARGE(2) — ordinal comparison is intentional.
     */
    private boolean isCompatible(SpotType available, SpotType required) {
        return available.ordinal() >= required.ordinal();
    }
}
