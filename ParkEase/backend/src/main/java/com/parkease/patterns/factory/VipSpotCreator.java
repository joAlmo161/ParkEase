package com.parkease.patterns.factory;

import com.parkease.model.VipSpot;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import org.springframework.stereotype.Component;

/** FACTORY METHOD PATTERN - Concrete Creator for VIP spots. */
@Component
public class VipSpotCreator extends ParkingSpotCreator {

    @Override
    protected ParkingSpot createSpot() {
        return new VipSpot();
    }

    @Override
    public ParkingType getType() {
        return ParkingType.VIP;
    }
}
