package com.parksmart.strategy;

/**
 * Factory for obtaining a PricingStrategy by name.
 * Keeps the strategy selection logic in one place — callers never
 * instantiate strategies directly, so swapping implementations is trivial.
 */
public class PricingStrategyFactory {

    public static final String HOURLY  = "hourly";
    public static final String FLAT    = "flat";
    public static final String PREMIUM = "premium";

    private PricingStrategyFactory() {}

    public static PricingStrategy getStrategy(String type) {
        return switch (type.toLowerCase()) {
            case HOURLY  -> new HourlyPricingStrategy();
            case FLAT    -> new FlatRatePricingStrategy();
            case PREMIUM -> new PremiumPricingStrategy();
            default      -> throw new IllegalArgumentException(
                    "Unknown pricing strategy: " + type
                    + ". Available: hourly, flat, premium");
        };
    }
}
