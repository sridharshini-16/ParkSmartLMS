package com.parksmart.strategy;

import java.time.Duration;

/**
 * Charges ₹20 per hour, rounding up to the nearest hour.
 * A vehicle parked for 1h 5m is billed for 2 hours.
 */
public class HourlyPricingStrategy implements PricingStrategy {

    private static final double RATE_PER_HOUR = 20.0;

    @Override
    public double calculate(Duration duration) {
        // toMinutes() / 60.0 gives fractional hours; ceil ensures partial hours are billed
        long minutes      = Math.max(duration.toMinutes(), 1); // minimum 1 minute
        long billedHours  = (long) Math.ceil(minutes / 60.0);
        return billedHours * RATE_PER_HOUR;
    }

    @Override
    public String strategyName() {
        return "Hourly (₹" + (int) RATE_PER_HOUR + "/hr, rounded up)";
    }
}
