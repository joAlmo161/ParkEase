package com.parkease.patterns.factory;

import com.parkease.model.RegularSpot;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import org.springframework.stereotype.Component;

/** FACTORY METHOD PATTERN - Concrete Creator for REGULAR spots. */
@Component
public class RegularSpotCreator extends ParkingSpotCreator {

    @Override
    protected ParkingSpot createSpot() {
        return new RegularSpot();
    }

    @Override
    public ParkingType getType() {
        return ParkingType.REGULAR;
    }
}
