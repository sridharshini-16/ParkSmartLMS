package com.parksmart;

import com.parksmart.exception.DuplicateVehicleException;
import com.parksmart.exception.InvalidTicketException;
import com.parksmart.exception.NoSpotAvailableException;
import com.parksmart.manager.ParkingManager;
import com.parksmart.model.*;
import com.parksmart.simulation.ParkingSimulator;
import com.parksmart.util.ParkingLotFactory;

import java.util.Scanner;

/**
 * Interactive CLI driver for the ParkSmart Lot Management System.
 *
 * Run this class with a standard Java 17+ JDK (no external dependencies).
 *
 * Compile:
 *   find src -name "*.java" | xargs javac -d out
 *
 * Run:
 *   java -cp out com.parksmart.Main
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("\n====================================================");
        System.out.println("  ParkSmart Lot Management System — v1.0");
        System.out.println("====================================================\n");

        // ── Build the lot: 3 floors, 10 bike / 15 car / 5 truck each ──
        ParkingLot lot = ParkingLotFactory.createStandardLot(
                "City Centre Parking",
                ParkingLotFactory.DEFAULT_FLOORS);

        ParkingManager manager   = new ParkingManager(lot);
        ParkingSimulator simulator = new ParkingSimulator(manager);

        // Show the initial display board
        manager.showDisplayBoard();

        // ── Scripted demo — park a few vehicles manually ──
        System.out.println("=== Scripted demo: parking 5 vehicles ===\n");

        parkSafe(manager, new Car("TN09AB1234"),   "hourly");
        parkSafe(manager, new Bike("TN22KL2468"),  "flat");
        parkSafe(manager, new Truck("MH12CD5678"), "premium");
        parkSafe(manager, new Car("KA03EF9012"),   "hourly");
        parkSafe(manager, new Bike("DL01GH3456"),  "flat");

        manager.showDisplayBoard();

        // ── Show all active tickets ──
        System.out.println("=== Active tickets ===");
        manager.getAllActiveTickets().forEach(t ->
                System.out.println("  " + t));
        System.out.println();

        // ── Exit one vehicle ──
        System.out.println("=== Exiting TN09AB1234 ===");
        manager.getAllActiveTickets().stream()
               .filter(t -> t.getVehicle().getLicensePlate().equals("TN09AB1234"))
               .findFirst()
               .ifPresent(t -> exitSafe(manager, t.getTicketId()));

        // ── Duplicate plate test ──
        System.out.println("=== Testing duplicate plate guard ===");
        parkSafe(manager, new Car("KA03EF9012"), "hourly"); // should be rejected

        // ── Auto-simulation for 5 seconds ──
        System.out.println("\n=== Starting auto-simulation for 5 seconds ===");
        simulator.start(800, 2);
        try { Thread.sleep(5000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        simulator.stop();

        manager.showDisplayBoard();
        manager.showAnalytics();

        // ── Interactive menu ──
        runInteractiveMenu(manager, simulator);
    }

    // ----------------------------------------------------------------
    // Interactive CLI
    // ----------------------------------------------------------------

    private static void runInteractiveMenu(ParkingManager manager,
                                            ParkingSimulator simulator) {
        Scanner sc = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("╔══════════════════════════════╗");
            System.out.println("║        MAIN MENU             ║");
            System.out.println("╠══════════════════════════════╣");
            System.out.println("║  1. Park a vehicle           ║");
            System.out.println("║  2. Exit a vehicle           ║");
            System.out.println("║  3. View display board       ║");
            System.out.println("║  4. View active tickets      ║");
            System.out.println("║  5. Analytics summary        ║");
            System.out.println("║  6. Simulate one entry       ║");
            System.out.println("║  7. Simulate one exit        ║");
            System.out.println("║  8. Exit program             ║");
            System.out.println("╚══════════════════════════════╝");
            System.out.print("Choice: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> menuPark(manager, sc);
                case "2" -> menuExit(manager, sc);
                case "3" -> manager.showDisplayBoard();
                case "4" -> {
                    var tickets = manager.getAllActiveTickets();
                    if (tickets.isEmpty()) System.out.println("No active tickets.\n");
                    else tickets.forEach(t -> System.out.println("  " + t));
                    System.out.println();
                }
                case "5" -> manager.showAnalytics();
                case "6" -> simulator.simulateOneEntry();
                case "7" -> simulator.simulateOneExit();
                case "8" -> exit = true;
                default  -> System.out.println("Invalid choice. Try again.\n");
            }
        }
        System.out.println("\nGoodbye! ParkSmart LMS shutting down.");
        sc.close();
    }

    private static void menuPark(ParkingManager manager, Scanner sc) {
        System.out.print("License plate: ");
        String plate = sc.nextLine().trim();

        System.out.print("Vehicle type (BIKE/CAR/TRUCK): ");
        String typeStr = sc.nextLine().trim().toUpperCase();

        System.out.print("Pricing strategy (hourly/flat/premium): ");
        String strategy = sc.nextLine().trim().toLowerCase();

        try {
            Vehicle vehicle = switch (typeStr) {
                case "BIKE"  -> new Bike(plate);
                case "TRUCK" -> new Truck(plate);
                default      -> new Car(plate);
            };
            Ticket ticket = manager.parkVehicle(vehicle, strategy);
            System.out.println("Parked! Ticket issued: " + ticket.getTicketId() + "\n");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + "\n");
        }
    }

    private static void menuExit(ParkingManager manager, Scanner sc) {
        System.out.print("Ticket ID (e.g. TKT-1001): ");
        String ticketId = sc.nextLine().trim();
        exitSafe(manager, ticketId);
    }

    // ----------------------------------------------------------------
    // Safe wrappers for scripted demo
    // ----------------------------------------------------------------

    private static void parkSafe(ParkingManager manager, Vehicle vehicle, String strategy) {
        try {
            manager.parkVehicle(vehicle, strategy);
        } catch (DuplicateVehicleException | NoSpotAvailableException e) {
            System.out.println("[WARN] " + e.getMessage());
        }
    }

    private static void exitSafe(ParkingManager manager, String ticketId) {
        try {
            manager.exitVehicle(ticketId);
        } catch (InvalidTicketException e) {
            System.out.println("[WARN] " + e.getMessage());
        }
    }
}
