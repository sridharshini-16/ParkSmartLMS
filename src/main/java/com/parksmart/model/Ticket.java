package com.parksmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable record of a vehicle's entry into the lot.
 * The ticket ties together: the vehicle, the assigned spot, and the clock.
 * Fee calculation happens at exit time, not here — keeping this class
 * a pure data holder (Single Responsibility).
 */
public class Ticket {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private final String         ticketId;
    private final Vehicle        vehicle;
    private final ParkingSpot    spot;
    private final LocalDateTime  entryTime;
    private final String         pricingStrategy; // label for display

    public Ticket(String ticketId, Vehicle vehicle, ParkingSpot spot,
                  String pricingStrategy) {
        this.ticketId        = ticketId;
        this.vehicle         = vehicle;
        this.spot            = spot;
        this.entryTime       = LocalDateTime.now();
        this.pricingStrategy = pricingStrategy;
    }

    public String        getTicketId()        { return ticketId; }
    public Vehicle       getVehicle()         { return vehicle; }
    public ParkingSpot   getSpot()            { return spot; }
    public LocalDateTime getEntryTime()       { return entryTime; }
    public String        getPricingStrategy() { return pricingStrategy; }

    @Override
    public String toString() {
        return String.format(
            "Ticket{id='%s', vehicle=%s, spot='%s', entry='%s', pricing='%s'}",
            ticketId, vehicle, spot.getSpotId(),
            entryTime.format(FMT), pricingStrategy);
    }
}
