package com.parksmart.manager;

import com.parksmart.display.DisplayBoard;
import com.parksmart.exception.DuplicateVehicleException;
import com.parksmart.exception.InvalidTicketException;
import com.parksmart.model.*;
import com.parksmart.strategy.PricingStrategy;
import com.parksmart.strategy.PricingStrategyFactory;
import com.parksmart.util.TicketIdGenerator;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Facade Pattern — single entry point for all parking operations.
 *
 * Responsibilities:
 *   - Validate and coordinate vehicle entry (parkVehicle)
 *   - Coordinate vehicle exit and fee collection (exitVehicle)
 *   - Delegate spot search to ParkingLot
 *   - Delegate fee calculation to PricingStrategy
 *   - Update analytics and display board
 *
 * Thread safety: ConcurrentHashMap guards the active-ticket registry.
 * Spot-level locking in ParkingSpot prevents two threads claiming the same spot.
 * The combination means this class is safe to call from multiple threads
 * (e.g. multiple entry-gate terminals) without external synchronisation.
 */
public class ParkingManager {

    private final ParkingLot     lot;
    private final DisplayBoard   displayBoard;
    private final AnalyticsTracker analytics;

    // ticketId → Ticket  (thread-safe)
    private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();

    // licensePlate → ticketId (to detect duplicates)
    private final Map<String, String> plateIndex = new ConcurrentHashMap<>();

    public ParkingManager(ParkingLot lot) {
        this.lot          = lot;
        this.displayBoard = new DisplayBoard(lot);
        this.analytics    = new AnalyticsTracker();
    }

    // ============================================================
    // ENTRY
    // ============================================================

    /**
     * Parks a vehicle and issues a ticket.
     *
     * @param vehicle          the incoming vehicle
     * @param strategyType     one of "hourly", "flat", "premium"
     * @return the issued Ticket
     * @throws DuplicateVehicleException if the plate is already inside
     * @throws NoSpotAvailableException  if no compatible spot exists
     */
    public Ticket parkVehicle(Vehicle vehicle, String strategyType) {
        String plate = vehicle.getLicensePlate();

        // Duplicate check — ConcurrentHashMap.putIfAbsent is atomic
        if (plateIndex.containsKey(plate)) {
            throw new DuplicateVehicleException(plate);
        }

        // Find and atomically claim nearest spot (throws if lot is full)
        ParkingSpot spot = lot.findAndPark(vehicle);

        // Build ticket
        PricingStrategy strategy = PricingStrategyFactory.getStrategy(strategyType);
        String ticketId = TicketIdGenerator.next();
        Ticket ticket = new Ticket(ticketId, vehicle, spot, strategy.strategyName());

        // Register — if two threads raced here with the same plate,
        // only one will succeed (putIfAbsent is atomic).
        String existingTicket = plateIndex.putIfAbsent(plate, ticketId);
        if (existingTicket != null) {
            // Lost the race; release the spot we just claimed
            spot.vacate();
            throw new DuplicateVehicleException(plate);
        }

        activeTickets.put(ticketId, ticket);

        // Update peak after every entry
        analytics.updatePeak(lot.occupancyPercentage());

        System.out.printf("[ENTRY] %s → Spot: %s | Ticket: %s | Strategy: %s%n",
                vehicle, spot.getSpotId(), ticketId, strategy.strategyName());

        return ticket;
    }

    // ============================================================
    // EXIT
    // ============================================================

    /**
     * Processes a vehicle exit, calculates fee, frees the spot.
     *
     * @param ticketId the ticket issued at entry
     * @param strategyOverride  optional — pass null to use the strategy stored on the ticket,
     *                          or a strategy name to override (e.g. "flat" for a discount)
     * @return ExitReceipt with duration and fee
     * @throws InvalidTicketException if the ticket is not found
     */
    public ExitReceipt exitVehicle(String ticketId, String strategyOverride) {
        Ticket ticket = activeTickets.remove(ticketId);
        if (ticket == null) throw new InvalidTicketException(ticketId);

        plateIndex.remove(ticket.getVehicle().getLicensePlate());

        LocalDateTime exitTime = LocalDateTime.now();
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);

        // Resolve strategy
        String strategyKey = strategyOverride != null
                ? strategyOverride
                : resolveStrategyKey(ticket.getPricingStrategy());
        PricingStrategy strategy = PricingStrategyFactory.getStrategy(strategyKey);

        double fee = strategy.calculate(duration);

        // Free the physical spot
        ticket.getSpot().vacate();

        ExitReceipt receipt = new ExitReceipt(ticket, exitTime, fee);
        analytics.record(receipt);

        System.out.print(receipt.printReceipt());
        return receipt;
    }

    /** Overload: exit without overriding the pricing strategy. */
    public ExitReceipt exitVehicle(String ticketId) {
        return exitVehicle(ticketId, null);
    }

    // ============================================================
    // QUERIES
    // ============================================================

    public Ticket getTicket(String ticketId) {
        Ticket t = activeTickets.get(ticketId);
        if (t == null) throw new InvalidTicketException(ticketId);
        return t;
    }

    public Collection<Ticket> getAllActiveTickets() {
        return Collections.unmodifiableCollection(activeTickets.values());
    }

    public void showDisplayBoard()  { displayBoard.display(); }
    public void showAnalytics()     { analytics.printSummary(); }
    public ParkingLot getLot()      { return lot; }
    public AnalyticsTracker getAnalytics() { return analytics; }

    // ============================================================
    // HELPERS
    // ============================================================

    /**
     * Maps the human-readable strategy name stored in a ticket back to
     * a factory key. Fragile but intentional — the name is the source of truth,
     * so we check prefixes rather than storing a key alongside the label.
     */
    private String resolveStrategyKey(String strategyName) {
        String lower = strategyName.toLowerCase();
        if (lower.startsWith("hourly"))  return PricingStrategyFactory.HOURLY;
        if (lower.startsWith("flat"))    return PricingStrategyFactory.FLAT;
        if (lower.startsWith("premium")) return PricingStrategyFactory.PREMIUM;
        return PricingStrategyFactory.HOURLY; // sensible default
    }
}
