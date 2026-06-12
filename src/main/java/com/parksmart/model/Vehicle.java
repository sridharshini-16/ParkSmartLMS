package com.parksmart.model;

import com.parksmart.enums.VehicleType;

/**
 * Base class for all vehicles entering the parking lot.
 *
 * Why abstract: Each vehicle type (Bike, Car, Truck) may carry
 * type-specific behaviour in future (e.g. weight limits, EV charging),
 * so we keep a clean hierarchy instead of a single class with a type flag.
 */
public abstract class Vehicle {

    private final String licensePlate;
    private final VehicleType vehicleType;

    protected Vehicle(String licensePlate, VehicleType vehicleType) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be empty.");
        }
        this.licensePlate = licensePlate.trim().toUpperCase();
        this.vehicleType  = vehicleType;
    }

    public String getLicensePlate() { return licensePlate; }
    public VehicleType getVehicleType() { return vehicleType; }

    @Override
    public String toString() {
        return vehicleType + "[" + licensePlate + "]";
    }
}
