package com.parksmart.util;

import com.parksmart.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a ParkingLot from a simple configuration.
 *
 * Changing the spot counts per type per floor is a one-line change here —
 * nothing in the business logic needs to know how the lot is wired up.
 */
public class ParkingLotFactory {

    /** Default spot counts per floor. Adjust to scale the lot. */
    public static final int DEFAULT_BIKE_SPOTS  = 10;
    public static final int DEFAULT_CAR_SPOTS   = 15;
    public static final int DEFAULT_TRUCK_SPOTS = 5;
    public static final int DEFAULT_FLOORS      = 3;

    private ParkingLotFactory() {}

    /**
     * Creates a standard lot with the given number of floors,
     * using the default spot counts per type.
     */
    public static ParkingLot createStandardLot(String lotName, int floorCount) {
        List<ParkingFloor> floors = new ArrayList<>();
        for (int f = 1; f <= floorCount; f++) {
            floors.add(buildFloor(f, DEFAULT_BIKE_SPOTS,
                                     DEFAULT_CAR_SPOTS,
                                     DEFAULT_TRUCK_SPOTS));
        }
        return new ParkingLot(lotName, floors);
    }

    /**
     * Creates a custom lot where each floor has the specified spot counts.
     */
    public static ParkingLot createCustomLot(String lotName,
                                             int floorCount,
                                             int bikeSpots,
                                             int carSpots,
                                             int truckSpots) {
        List<ParkingFloor> floors = new ArrayList<>();
        for (int f = 1; f <= floorCount; f++) {
            floors.add(buildFloor(f, bikeSpots, carSpots, truckSpots));
        }
        return new ParkingLot(lotName, floors);
    }

    // ---------------------------------------------------------------

    private static ParkingFloor buildFloor(int floorNum,
                                           int bikeCount,
                                           int carCount,
                                           int truckCount) {
        String floorId = "Floor-" + floorNum;
        List<ParkingSpot> spots = new ArrayList<>();

        // Spots are added in type-order; within each type, numbered 01..N
        // This ordering determines "nearest spot first" during search.
        for (int i = 1; i <= bikeCount;  i++) spots.add(new BikeSpot( floorId + "-B" + pad(i)));
        for (int i = 1; i <= carCount;   i++) spots.add(new CarSpot(  floorId + "-C" + pad(i)));
        for (int i = 1; i <= truckCount; i++) spots.add(new TruckSpot(floorId + "-T" + pad(i)));

        return new ParkingFloor(floorId, floorNum, spots);
    }

    private static String pad(int n) {
        return String.format("%02d", n);
    }
}
