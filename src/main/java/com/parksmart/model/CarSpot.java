package com.parksmart.model;

import com.parksmart.enums.VehicleType;

public class CarSpot extends ParkingSpot {
    public CarSpot(String spotId) {
        super(spotId, VehicleType.CAR);
    }
}
