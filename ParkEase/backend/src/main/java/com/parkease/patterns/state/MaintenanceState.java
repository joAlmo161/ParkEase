package com.parkease.patterns.state;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * STATE PATTERN - Concrete State: MAINTENANCE.
 * Allowed:  Maintenance -> Available  (maintenance finished)
 * Refused:  booking, arrival, completing.
 */
public class MaintenanceState extends SpotState {

    public MaintenanceState(ParkingSpot spot) {
        super(spot);
    }

    @Override
    public SpotStatus getStatus() {
        return SpotStatus.MAINTENANCE;
    }

    @Override
    public void finishMaintenance() {
        spot.setState(new AvailableState(spot));
    }

    @Override
    public boolean canBeDeleted() {
        return true;
    }
}
