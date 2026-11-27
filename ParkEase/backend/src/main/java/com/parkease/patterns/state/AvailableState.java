package com.parkease.patterns.state;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * STATE PATTERN - Concrete State: AVAILABLE.
 * Allowed:  Available -> Reserved     (customer books)
 *           Available -> Maintenance  (admin marks for maintenance)
 */
public class AvailableState extends SpotState {

    public AvailableState(ParkingSpot spot) {
        super(spot);
    }

    @Override
    public SpotStatus getStatus() {
        return SpotStatus.AVAILABLE;
    }

    @Override
    public void reserve() {
        spot.setState(new ReservedState(spot));
    }

    @Override
    public void startMaintenance() {
        spot.setState(new MaintenanceState(spot));
    }

    @Override
    public boolean canBeDeleted() {
        return true;
    }
}
