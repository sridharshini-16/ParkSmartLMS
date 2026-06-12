package com.parksmart.strategy;

import java.time.Duration;

/**
 * Premium rate: ₹40/hour with a minimum charge of ₹80.
 * Designed for priority/covered spots or overnight parking.
 */
public class PremiumPricingStrategy implements PricingStrategy {

    private static final double RATE_PER_HOUR = 40.0;
    private static final double MINIMUM_FEE   = 80.0;

    @Override
    public double calculate(Duration duration) {
        long minutes     = Math.max(duration.toMinutes(), 1);
        long billedHours = (long) Math.ceil(minutes / 60.0);
        double computed  = billedHours * RATE_PER_HOUR;
        return Math.max(computed, MINIMUM_FEE);
    }

    @Override
    public String strategyName() {
        return "Premium (₹" + (int) RATE_PER_HOUR + "/hr, min ₹" + (int) MINIMUM_FEE + ")";
    }
}
