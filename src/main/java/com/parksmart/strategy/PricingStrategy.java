package com.parksmart.strategy;

import java.time.Duration;

/**
 * Strategy Pattern — defines the contract for fee calculation.
 *
 * Any new pricing model (weekend rates, membership discount, EV charging)
 * only needs to implement this interface. The ParkingManager is never
 * modified — open/closed principle in action.
 */
public interface PricingStrategy {

    /**
     * Calculate the fee for the given parking duration.
     *
     * @param duration how long the vehicle was parked
     * @return fee in rupees (₹)
     */
    double calculate(Duration duration);

    /** Human-readable name shown on tickets and receipts. */
    String strategyName();
}
