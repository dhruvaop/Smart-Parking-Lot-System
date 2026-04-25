package com.parking.model;

import com.parking.enums.SpotType;

import java.util.UUID;


public class ParkingSpot {

    private final String   spotId;
    private final int      floorNumber;
    private final String   spotNumber;
    private final SpotType spotType;
    private volatile boolean available;

    public ParkingSpot(int floorNumber, String spotNumber, SpotType spotType) {
        this.spotId      = UUID.randomUUID().toString();
        this.floorNumber = floorNumber;
        this.spotNumber  = spotNumber;
        this.spotType    = spotType;
        this.available   = true;
    }

    public String   getSpotId()      { return spotId; }
    public int      getFloorNumber() { return floorNumber; }
    public String   getSpotNumber()  { return spotNumber; }
    public SpotType getSpotType()    { return spotType; }
    public boolean  isAvailable()    { return available; }

    /** Called only while holding the per-spot lock inside an allocation strategy. */
    public void occupy()  { this.available = false; }
    public void release() { this.available = true;  }

    @Override
    public String toString() {
        return String.format("Spot[floor=%d, num=%s, type=%s, avail=%b]",
                floorNumber, spotNumber, spotType, available);
    }
}
