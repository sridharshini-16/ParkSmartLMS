package com.parksmart.exception;

/**
 * Thrown when a vehicle with the same license plate is already inside the lot.
 */
public class DuplicateVehicleException extends RuntimeException {

    public DuplicateVehicleException(String licensePlate) {
        super("Vehicle with plate " + licensePlate + " is already parked in the lot.");
    }
}
