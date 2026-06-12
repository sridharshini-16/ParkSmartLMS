package com.parksmart.model;

import com.parksmart.enums.VehicleType;

public class BikeSpot extends ParkingSpot {
    public BikeSpot(String spotId) {
        super(spotId, VehicleType.BIKE);
    }
}
