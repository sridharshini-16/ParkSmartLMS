package com.parksmart.strategy;

import java.time.Duration;

/**
 * Flat fee of ₹50 regardless of how long the vehicle stays.
 * Useful for short-stay zones or event parking.
 */
public class FlatRatePricingStrategy implements PricingStrategy {

    private static final double FLAT_FEE = 50.0;

    @Override
    public double calculate(Duration duration) {
        return FLAT_FEE;
    }

    @Override
    public String strategyName() {
        return "Flat Rate (₹" + (int) FLAT_FEE + " fixed)";
    }
}
