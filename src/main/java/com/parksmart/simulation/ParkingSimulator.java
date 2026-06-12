package com.parksmart.simulation;

import com.parksmart.enums.VehicleType;
import com.parksmart.exception.DuplicateVehicleException;
import com.parksmart.exception.InvalidTicketException;
import com.parksmart.exception.NoSpotAvailableException;
import com.parksmart.manager.ParkingManager;
import com.parksmart.model.*;
import com.parksmart.strategy.PricingStrategyFactory;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Drives random vehicle arrivals and departures to demonstrate the system
 * under realistic load. Identical to the JavaScript simulation in the UI,
 * but running inside the JVM.
 *
 * Uses a ScheduledExecutorService so it can be run in the background without
 * blocking the main thread — multiple "gate threads" fire simultaneously to
 * exercise the concurrency guarantees.
 */
public class ParkingSimulator {

    private static final String[] PLATES = {
        "TN09AB1234","MH12CD5678","KA03EF9012","DL01GH3456","UP16IJ7890",
        "TN22KL2468","KA05MN1357","MH04OP9753","GJ01QR8642","RJ14ST5319",
        "TN07UV4281","AP28WX6543","TN33YZ1122","KL07AA9988","TS09BB7766",
        "TN01ZA3344","HR26BB9900","PB10CC1122","WB24DD3344","MH43EE5566"
    };

    private static final VehicleType[] TYPES   = VehicleType.values();
    private static final String[]      STRATEGIES = {
        PricingStrategyFactory.HOURLY,
        PricingStrategyFactory.FLAT,
        PricingStrategyFactory.PREMIUM
    };

    private final ParkingManager manager;
    private final Random         rng     = new Random();
    private final Deque<String>  ticketQueue = new ArrayDeque<>(); // tickets to exit
    private ScheduledExecutorService scheduler;
    private volatile boolean running = false;

    public ParkingSimulator(ParkingManager manager) {
        this.manager = manager;
    }

    // ---------------------------------------------------------------

    /** Fires one random entry. Safe to call manually from Main. */
    public void simulateOneEntry() {
        String plate    = PLATES[rng.nextInt(PLATES.length)];
        VehicleType type = TYPES[rng.nextInt(TYPES.length)];
        String strategy  = STRATEGIES[rng.nextInt(STRATEGIES.length)];

        try {
            Vehicle vehicle = createVehicle(plate, type);
            Ticket ticket   = manager.parkVehicle(vehicle, strategy);
            synchronized (ticketQueue) { ticketQueue.addLast(ticket.getTicketId()); }
        } catch (DuplicateVehicleException | NoSpotAvailableException e) {
            System.out.println("[SIM] Entry skipped: " + e.getMessage());
        }
    }

    /** Fires one random exit from parked vehicles. Safe to call manually. */
    public void simulateOneExit() {
        String ticketId;
        synchronized (ticketQueue) {
            if (ticketQueue.isEmpty()) {
                System.out.println("[SIM] No vehicles to exit yet.");
                return;
            }
            ticketId = ticketQueue.pollFirst();
        }
        try {
            manager.exitVehicle(ticketId);
        } catch (InvalidTicketException e) {
            System.out.println("[SIM] Exit skipped: " + e.getMessage());
        }
    }

    /**
     * Starts the background simulation.
     *
     * @param intervalMs how often (milliseconds) the simulator fires
     * @param threads    how many gate threads run concurrently
     */
    public void start(long intervalMs, int threads) {
        if (running) return;
        running   = true;
        scheduler = Executors.newScheduledThreadPool(threads);

        scheduler.scheduleAtFixedRate(() -> {
            int occ = manager.getLot().occupancyPercentage();
            // Smart load balancing — mirror the UI simulation's behaviour
            if (occ > 85) {
                simulateOneExit();
            } else if (occ < 40) {
                simulateOneEntry();
            } else {
                if (rng.nextBoolean()) simulateOneEntry(); else simulateOneExit();
            }
        }, 0, intervalMs, TimeUnit.MILLISECONDS);

        System.out.println("[SIM] Auto-simulation started (" + threads + " gate threads, "
                + intervalMs + "ms interval).");
    }

    /** Stops the background simulation gracefully. */
    public void stop() {
        if (!running) return;
        running = false;
        scheduler.shutdown();
        try { scheduler.awaitTermination(3, TimeUnit.SECONDS); }
        catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        System.out.println("[SIM] Auto-simulation stopped.");
    }

    // ---------------------------------------------------------------

    private Vehicle createVehicle(String plate, VehicleType type) {
        return switch (type) {
            case BIKE  -> new Bike(plate);
            case CAR   -> new Car(plate);
            case TRUCK -> new Truck(plate);
        };
    }
}
