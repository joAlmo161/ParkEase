package com.parkease.model;

import java.util.List;

/** Factory Method - Concrete Product. Created only by EvSpotCreator. */
public class EvSpot extends ParkingSpot {

    @Override
    public ParkingType getType() {
        return ParkingType.EV;
    }

    @Override
    public double getDefaultHourlyPrice() {
        return 15.0;
    }

    @Override
    public List<String> getFeatures() {
        return List.of("22 kW Type 2 charger", "Charger connection fee 5 SAR", "Covered parking");
    }
}
