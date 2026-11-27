package com.parkease.patterns.state;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * STATE PATTERN - Concrete State: RESERVED.
 * Allowed:  Reserved -> Available  (reservation cancelled)
 *           Reserved -> Occupied   (admin confirms the driver arrived)
 * Refused:  reserving again, maintenance, completing, deleting.
 */
public class ReservedState extends SpotState {

    public ReservedState(ParkingSpot spot) {
        super(spot);
    }

    @Override
    public SpotStatus getStatus() {
        return SpotStatus.RESERVED;
    }

    @Override
    public void cancelReservation() {
        spot.setState(new AvailableState(spot));
    }

    @Override
    public void confirmArrival() {
        spot.setState(new OccupiedState(spot));
    }
}
