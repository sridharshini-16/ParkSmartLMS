package com.parksmart.exception;

/**
 * Thrown when no suitable spot is found for the incoming vehicle.
 */
public class NoSpotAvailableException extends RuntimeException {

    public NoSpotAvailableException(String vehicleType) {
        super("No available spot found for vehicle type: " + vehicleType
                + ". The lot may be full for this category.");
    }
}
