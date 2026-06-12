package com.parksmart.model;

import com.parksmart.enums.SpotStatus;
import com.parksmart.enums.VehicleType;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Represents a single physical parking spot.
 *
 * Thread safety: A ReentrantLock guards the park/leave cycle so that two
 * threads racing to grab the same spot cannot both succeed. The lock is
 * fair (FIFO) to prevent starvation under high concurrency.
 *
 * Why abstract: BikeSpot / CarSpot / TruckSpot can override canFit() later
 * to add vehicle-size or weight constraints without touching this class.
 */
public abstract class ParkingSpot {

    private final String spotId;
    private final VehicleType supportedType;
    private final ReentrantLock lock = new ReentrantLock(true); // fair lock

    private SpotStatus status = SpotStatus.FREE;
    private Vehicle parkedVehicle = null;

    protected ParkingSpot(String spotId, VehicleType supportedType) {
        this.spotId        = spotId;
        this.supportedType = supportedType;
    }

    /** Returns true if this spot accepts the vehicle and is currently free. */
    public boolean canFit(Vehicle vehicle) {
        return status == SpotStatus.FREE
                && vehicle.getVehicleType() == supportedType;
    }

    /**
     * Attempts to atomically claim this spot for the given vehicle.
     *
     * @return true if the spot was successfully claimed, false if someone
     *         else grabbed it first (callers should look for the next spot).
     */
    public boolean park(Vehicle vehicle) {
        lock.lock();
        try {
            if (!canFit(vehicle)) return false;
            this.parkedVehicle = vehicle;
            this.status        = SpotStatus.OCCUPIED;
            return true;
        } finally {
            lock.unlock();
        }
    }

    /** Frees the spot. Called on vehicle exit. */
    public void vacate() {
        lock.lock();
        try {
            this.parkedVehicle = null;
            this.status        = SpotStatus.FREE;
        } finally {
            lock.unlock();
        }
    }

    public String     getSpotId()        { return spotId; }
    public VehicleType getSupportedType() { return supportedType; }
    public SpotStatus  getStatus()        { return status; }
    public Vehicle     getParkedVehicle() { return parkedVehicle; }
    public boolean     isOccupied()       { return status == SpotStatus.OCCUPIED; }

    @Override
    public String toString() {
        return spotId + "(" + supportedType + "|" + status + ")";
    }
}
