package com.parkease.patterns.state;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * STATE PATTERN - Concrete State: OCCUPIED.
 * Allowed:  Occupied -> Available  (parking completed)
 * Refused:  reserving, cancelling, maintenance, deleting.
 */
public class OccupiedState extends SpotState {

    public OccupiedState(ParkingSpot spot) {
        super(spot);
    }

    @Override
    public SpotStatus getStatus() {
        return SpotStatus.OCCUPIED;
    }

    @Override
    public void completeParking() {
        spot.setState(new AvailableState(spot));
    }
}
