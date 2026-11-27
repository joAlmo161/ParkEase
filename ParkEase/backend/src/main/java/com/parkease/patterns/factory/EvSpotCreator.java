package com.parkease.patterns.factory;

import com.parkease.model.EvSpot;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import org.springframework.stereotype.Component;

/** FACTORY METHOD PATTERN - Concrete Creator for EV spots. */
@Component
public class EvSpotCreator extends ParkingSpotCreator {

    @Override
    protected ParkingSpot createSpot() {
        return new EvSpot();
    }

    @Override
    public ParkingType getType() {
        return ParkingType.EV;
    }
}
