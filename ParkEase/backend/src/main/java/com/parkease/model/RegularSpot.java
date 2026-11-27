package com.parkease.model;

import java.util.List;

/** Factory Method - Concrete Product. Created only by RegularSpotCreator. */
public class RegularSpot extends ParkingSpot {

    @Override
    public ParkingType getType() {
        return ParkingType.REGULAR;
    }

    @Override
    public double getDefaultHourlyPrice() {
        return 10.0;
    }

    @Override
    public List<String> getFeatures() {
        return List.of("Standard bay", "Open-air", "Short walk to entrance");
    }
}
