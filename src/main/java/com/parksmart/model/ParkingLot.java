package com.parksmart.model;

import com.parksmart.enums.VehicleType;
import com.parksmart.exception.NoSpotAvailableException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Aggregate root for the parking lot.
 *
 * Searching starts from Floor 1 and descends — this models "nearest available
 * spot first" because lower floors are physically closer to the entrance.
 *
 * ParkingLot itself is stateless beyond the floor list; it delegates all
 * concurrency handling down to ParkingSpot.
 */
public class ParkingLot {

    private final String            lotName;
    private final List<ParkingFloor> floors;

    public ParkingLot(String lotName, List<ParkingFloor> floors) {
        this.lotName = lotName;
        this.floors  = floors;
    }

    /**
     * Locates and claims the nearest available spot for the given vehicle.
     *
     * @throws NoSpotAvailableException if every floor is full for this type
     */
    public ParkingSpot findAndPark(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.findAndParkVehicle(vehicle);
            if (spot.isPresent()) return spot.get();
        }
        throw new NoSpotAvailableException(vehicle.getVehicleType().name());
    }

    public long totalSpots() {
        return floors.stream().mapToLong(f -> f.getSpots().size()).sum();
    }

    public long totalFreeSpots() {
        return floors.stream().mapToLong(ParkingFloor::totalFreeSpots).sum();
    }

    public long totalOccupied() {
        return totalSpots() - totalFreeSpots();
    }

    public int occupancyPercentage() {
        long total = totalSpots();
        return total == 0 ? 0 : (int) Math.round(totalOccupied() * 100.0 / total);
    }

    public long freeSpotsForType(VehicleType type) {
        return floors.stream()
                .flatMap(f -> f.getSpots().stream())
                .filter(s -> s.getSupportedType() == type && !s.isOccupied())
                .count();
    }

    public String           getLotName() { return lotName; }
    public List<ParkingFloor> getFloors() { return Collections.unmodifiableList(floors); }
}
