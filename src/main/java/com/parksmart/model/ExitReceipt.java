package com.parksmart.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Returned to the caller after a successful exit.
 * Carries all the information needed to print a receipt or update analytics.
 */
public class ExitReceipt {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private final Ticket        ticket;
    private final LocalDateTime exitTime;
    private final Duration      parkedDuration;
    private final double        fee;

    public ExitReceipt(Ticket ticket, LocalDateTime exitTime, double fee) {
        this.ticket         = ticket;
        this.exitTime       = exitTime;
        this.parkedDuration = Duration.between(ticket.getEntryTime(), exitTime);
        this.fee            = fee;
    }

    public Ticket        getTicket()         { return ticket; }
    public LocalDateTime getExitTime()       { return exitTime; }
    public Duration      getParkedDuration() { return parkedDuration; }
    public double        getFee()            { return fee; }

    /** Nicely formatted console receipt. */
    public String printReceipt() {
        long hours   = parkedDuration.toHours();
        long minutes = parkedDuration.toMinutesPart();
        long seconds = parkedDuration.toSecondsPart();

        return "\n╔══════════════════════════════════════════╗"
             + "\n║          ParkSmart — EXIT RECEIPT        ║"
             + "\n╠══════════════════════════════════════════╣"
             + String.format("\n║  Ticket ID   : %-26s║", ticket.getTicketId())
             + String.format("\n║  Vehicle     : %-26s║", ticket.getVehicle())
             + String.format("\n║  Spot        : %-26s║", ticket.getSpot().getSpotId())
             + String.format("\n║  Entry       : %-26s║", ticket.getEntryTime().format(FMT))
             + String.format("\n║  Exit        : %-26s║", exitTime.format(FMT))
             + String.format("\n║  Duration    : %dh %dm %ds%-18s║", hours, minutes, seconds, "")
             + String.format("\n║  Strategy    : %-26s║", ticket.getPricingStrategy())
             + "\n╠══════════════════════════════════════════╣"
             + String.format("\n║  TOTAL FEE   : ₹%-25.2f║", fee)
             + "\n╚══════════════════════════════════════════╝\n";
    }

    @Override
    public String toString() { return printReceipt(); }
}
