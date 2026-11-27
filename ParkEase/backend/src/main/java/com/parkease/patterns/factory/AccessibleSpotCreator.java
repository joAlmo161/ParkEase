package com.parkease.patterns.factory;

import com.parkease.model.AccessibleSpot;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import org.springframework.stereotype.Component;

/** FACTORY METHOD PATTERN - Concrete Creator for ACCESSIBLE spots. */
@Component
public class AccessibleSpotCreator extends ParkingSpotCreator {

    @Override
    protected ParkingSpot createSpot() {
        return new AccessibleSpot();
    }

    @Override
    public ParkingType getType() {
        return ParkingType.ACCESSIBLE;
    }
}
