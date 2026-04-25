package com.parking.service;

import com.parking.enums.SpotType;
import com.parking.model.ParkingSpot;

import java.util.ArrayList;
import java.util.List;


public class ParkingLotFactory {

    private ParkingLotFactory() {}   // static factory — no instantiation

    public static List<ParkingSpot> buildDefaultLot() {
        List<ParkingSpot> spots = new ArrayList<>();

        addFloor(spots, 1, 5, 5, 2);
        addFloor(spots, 2, 5, 5, 2);
        addFloor(spots, 3, 3, 3, 1);

        return spots;
    }

    /**
     * Builds a custom lot floor by floor.
     *
     * @param floors array where index 0 = floor 1;
     *               each element is int[]{smallCount, mediumCount, largeCount}
     */
    public static List<ParkingSpot> buildCustomLot(int[][] floors) {
        List<ParkingSpot> spots = new ArrayList<>();
        for (int f = 0; f < floors.length; f++) {
            int floorNumber = f + 1;
            addFloor(spots, floorNumber, floors[f][0], floors[f][1], floors[f][2]);
        }
        return spots;
    }

    // ── private ───────────────────────────────────────────────────────────

    private static void addFloor(List<ParkingSpot> spots,
                                 int floor,
                                 int smallCount,
                                 int mediumCount,
                                 int largeCount) {
        int seq = 1;
        seq = addSpots(spots, floor, SpotType.SMALL,  smallCount,  seq);
        seq = addSpots(spots, floor, SpotType.MEDIUM, mediumCount, seq);
             addSpots(spots, floor, SpotType.LARGE,  largeCount,  seq);
    }

    private static int addSpots(List<ParkingSpot> spots,
                                 int floor,
                                 SpotType type,
                                 int count,
                                 int startSeq) {
        for (int i = 0; i < count; i++) {
            String spotNumber = String.format("%s%02d", type.name().charAt(0), startSeq + i);
            spots.add(new ParkingSpot(floor, spotNumber, type));
        }
        return startSeq + count;
    }
}
