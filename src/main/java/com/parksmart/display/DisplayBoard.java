package com.parksmart.display;

import com.parksmart.enums.VehicleType;
import com.parksmart.model.ParkingFloor;
import com.parksmart.model.ParkingLot;

import java.util.Map;

/**
 * Live availability board — mirrors what you'd see on a physical LED display
 * at the entrance of a parking structure.
 *
 * This class is purely a view/renderer. It holds a reference to the lot and
 * prints the current state on demand — no caching, no stale data.
 */
public class DisplayBoard {

    private final ParkingLot lot;

    public DisplayBoard(ParkingLot lot) {
        this.lot = lot;
    }

    /** Prints a formatted availability snapshot to stdout. */
    public void display() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-52s║%n", "PARKSMART — " + lot.getLotName().toUpperCase() + " LIVE AVAILABILITY");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf( "║  %-12s %-12s %-12s %-12s ║%n", "FLOOR", "🏍 BIKE", "🚗 CAR", "🚛 TRUCK");
        System.out.println("╠══════════════════════════════════════════════════════╣");

        for (ParkingFloor floor : lot.getFloors()) {
            Map<VehicleType, Long> avail = floor.getAvailabilityByType();
            Map<VehicleType, Long> total = floor.getTotalByType();

            System.out.printf("║  %-12s %-12s %-12s %-12s ║%n",
                    floor.getFloorId(),
                    formatCount(avail.getOrDefault(VehicleType.BIKE,  0L),
                                total.getOrDefault(VehicleType.BIKE,  0L)),
                    formatCount(avail.getOrDefault(VehicleType.CAR,   0L),
                                total.getOrDefault(VehicleType.CAR,   0L)),
                    formatCount(avail.getOrDefault(VehicleType.TRUCK, 0L),
                                total.getOrDefault(VehicleType.TRUCK, 0L)));
        }

        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf( "║  Total: %-7d  Occupied: %-7d  Free: %-11d║%n",
                lot.totalSpots(), lot.totalOccupied(), lot.totalFreeSpots());
        System.out.printf( "║  Overall occupancy: %-32s║%n",
                lot.occupancyPercentage() + "%");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
    }

    private String formatCount(long free, long total) {
        String tag = free == 0 ? "FULL" : free <= 2 ? "LOW" : "OK";
        return free + "/" + total + " [" + tag + "]";
    }
}
