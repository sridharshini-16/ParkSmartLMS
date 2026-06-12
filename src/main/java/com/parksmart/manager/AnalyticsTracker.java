package com.parksmart.manager;

import com.parksmart.model.ExitReceipt;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * Lightweight analytics collector.
 *
 * Uses lock-free accumulators (LongAdder, AtomicInteger) so analytics
 * recording never becomes a bottleneck under concurrent traffic.
 *
 * Keeps the last N receipts in memory for the "exit history" view.
 */
public class AnalyticsTracker {

    private static final int MAX_HISTORY = 50;

    private final LongAdder    totalRevenueMillis = new LongAdder();
    private final LongAdder    totalDurationMillis = new LongAdder();
    private final AtomicInteger vehiclesServed     = new AtomicInteger(0);
    private int peakOccupancyPercent = 0;

    private final List<ExitReceipt> recentExits =
            Collections.synchronizedList(new ArrayList<>());

    public synchronized void record(ExitReceipt receipt) {
        totalRevenueMillis.add((long)(receipt.getFee() * 100));   // store as paise
        totalDurationMillis.add(receipt.getParkedDuration().toMillis());
        vehiclesServed.incrementAndGet();

        recentExits.add(0, receipt); // latest first
        if (recentExits.size() > MAX_HISTORY) {
            recentExits.remove(recentExits.size() - 1);
        }
    }

    public synchronized void updatePeak(int currentOccupancyPercent) {
        if (currentOccupancyPercent > peakOccupancyPercent) {
            peakOccupancyPercent = currentOccupancyPercent;
        }
    }

    public double getTotalRevenue() {
        return totalRevenueMillis.sum() / 100.0;
    }

    public int getVehiclesServed() {
        return vehiclesServed.get();
    }

    public String getAverageDuration() {
        int served = vehiclesServed.get();
        if (served == 0) return "N/A";
        long avgMs = totalDurationMillis.sum() / served;
        Duration avg = Duration.ofMillis(avgMs);
        return avg.toHours() + "h " + avg.toMinutesPart() + "m";
    }

    public int getPeakOccupancyPercent() {
        return peakOccupancyPercent;
    }

    public List<ExitReceipt> getRecentExits() {
        return Collections.unmodifiableList(recentExits);
    }

    public void printSummary() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         ANALYTICS SUMMARY            ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf( "║  Vehicles served  : %-16d║%n", getVehiclesServed());
        System.out.printf( "║  Total revenue    : ₹%-15.2f║%n", getTotalRevenue());
        System.out.printf( "║  Average duration : %-16s║%n", getAverageDuration());
        System.out.printf( "║  Peak occupancy   : %-15s ║%n", getPeakOccupancyPercent() + "%");
        System.out.println("╚══════════════════════════════════════╝\n");
    }
}
