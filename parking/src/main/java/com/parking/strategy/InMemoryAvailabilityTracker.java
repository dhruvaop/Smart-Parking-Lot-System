package com.parking.strategy;

import com.parking.enums.SpotType;
import com.parking.enums.VehicleType;
import com.parking.model.ParkingSpot;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;


public class InMemoryAvailabilityTracker implements AvailabilityTracker {

    private final Map<String, AtomicInteger> counts = new ConcurrentHashMap<>();

    public InMemoryAvailabilityTracker(List<ParkingSpot> allSpots) {
        for (ParkingSpot spot : allSpots) {
            counts.computeIfAbsent(key(spot), k -> new AtomicInteger(0))
                  .incrementAndGet();
        }
    }

    @Override
    public void onSpotOccupied(ParkingSpot spot) {
        AtomicInteger counter = counts.get(key(spot));
        if (counter != null) counter.decrementAndGet();
    }

    @Override
    public void onSpotReleased(ParkingSpot spot) {
        AtomicInteger counter = counts.get(key(spot));
        if (counter != null) counter.incrementAndGet();
    }

    @Override
    public int availableCount(VehicleType vehicleType) {
        SpotType required = vehicleType.getRequiredSpotType();
        return counts.entrySet().stream()
                .filter(e -> {
                    // key = "floor:N:SPOT_TYPE" — extract last segment
                    String[] parts = e.getKey().split(":");
                    SpotType st = SpotType.valueOf(parts[2]);
                    return st.ordinal() >= required.ordinal();
                })
                .mapToInt(e -> Math.max(0, e.getValue().get()))
                .sum();
    }

    @Override
    public void printSummary() {
        System.out.println();
        System.out.println("┌─── Real-time availability snapshot ────────────────┐");
        counts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> System.out.printf("│  %-28s : %3d spots  │%n",
                        e.getKey(), e.getValue().get()));
        System.out.println("└────────────────────────────────────────────────────┘");
        System.out.println();
    }

    // ── private ───────────────────────────────────────────────────────────

    private String key(ParkingSpot spot) {
        return "floor:" + spot.getFloorNumber() + ":" + spot.getSpotType();
    }
}
