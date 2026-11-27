package com.parkease.model;

import java.util.List;

/** Factory Method - Concrete Product. Created only by VipSpotCreator. */
public class VipSpot extends ParkingSpot {

    @Override
    public ParkingType getType() {
        return ParkingType.VIP;
    }

    @Override
    public double getDefaultHourlyPrice() {
        return 20.0;
    }

    @Override
    public List<String> getFeatures() {
        return List.of("Covered parking", "Next to main entrance", "Wide bay", "Minimum 2 hours billed");
    }
}
