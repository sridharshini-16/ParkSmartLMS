package com.parksmart.model;

import com.parksmart.enums.VehicleType;

public class TruckSpot extends ParkingSpot {
    public TruckSpot(String spotId) {
        super(spotId, VehicleType.TRUCK);
    }
}
