package com.parksmart.model;

import com.parksmart.enums.VehicleType;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * One floor of the parking lot.
 *
 * Spots are kept in insertion order — the first free spot found is always
 * the physically closest to the entrance ramp (simulating "nearest spot" logic).
 *
 * Thread safety: spot-level locking in ParkingSpot.park() ensures two
 * threads racing to claim the same spot are serialised correctly here.
 */
public class ParkingFloor {

    private final String           floorId;
    private final int              floorNumber;
    private final List<ParkingSpot> spots;

    public ParkingFloor(String floorId, int floorNumber, List<ParkingSpot> spots) {
        this.floorId     = floorId;
        this.floorNumber = floorNumber;
        this.spots       = spots; // ordered by proximity
    }

    /**
     * Finds and atomically claims the nearest available spot for the vehicle.
     * Returns empty if no compatible free spot exists on this floor.
     */
    public Optional<ParkingSpot> findAndParkVehicle(Vehicle vehicle) {
        for (ParkingSpot spot : spots) {
            if (spot.canFit(vehicle) && spot.park(vehicle)) {
                return Optional.of(spot);
            }
        }
        return Optional.empty();
    }

    /** Count of free spots per vehicle type — used by the display board. */
    public Map<VehicleType, Long> getAvailabilityByType() {
        return spots.stream()
                .filter(s -> !s.isOccupied())
                .collect(Collectors.groupingBy(
                        ParkingSpot::getSupportedType,
                        Collectors.counting()));
    }

    /** Total spots per type. */
    public Map<VehicleType, Long> getTotalByType() {
        return spots.stream()
                .collect(Collectors.groupingBy(
                        ParkingSpot::getSupportedType,
                        Collectors.counting()));
    }

    public long totalFreeSpots() {
        return spots.stream().filter(s -> !s.isOccupied()).count();
    }

    public long totalOccupiedSpots() {
        return spots.stream().filter(ParkingSpot::isOccupied).count();
    }

    public List<ParkingSpot> getSpots()   { return Collections.unmodifiableList(spots); }
    public String            getFloorId() { return floorId; }
    public int               getFloorNumber() { return floorNumber; }

    @Override
    public String toString() {
        return floorId + " [" + totalFreeSpots() + " free / " + spots.size() + " total]";
    }
}
