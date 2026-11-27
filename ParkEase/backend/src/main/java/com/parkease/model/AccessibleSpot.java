package com.parkease.model;

import java.util.List;

/** Factory Method - Concrete Product. Created only by AccessibleSpotCreator. */
public class AccessibleSpot extends ParkingSpot {

    @Override
    public ParkingType getType() {
        return ParkingType.ACCESSIBLE;
    }

    @Override
    public double getDefaultHourlyPrice() {
        return 10.0;
    }

    @Override
    public List<String> getFeatures() {
        return List.of("Extra-wide bay", "Step-free access", "Closest to elevator");
    }
}
