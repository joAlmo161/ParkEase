package com.parkease.patterns.state;

import com.parkease.exception.InvalidStateTransitionException;
import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * STATE PATTERN - the State.
 *
 * Every action a parking spot supports is declared here.
 * By default every action is REFUSED. Each concrete state overrides ONLY the
 * actions that are allowed in that status and decides which state comes next.
 *
 * Result: the allowed transitions are explicit, and the ParkingSpot (the context)
 * contains no if/switch on its status.
 */
public abstract class SpotState {

    protected final ParkingSpot spot;   // the context this state belongs to

    protected SpotState(ParkingSpot spot) {
        this.spot = spot;
    }

    public abstract SpotStatus getStatus();

    public void reserve() {
        refuse("be reserved");
    }

    public void cancelReservation() {
        refuse("have a reservation cancelled");
    }

    public void confirmArrival() {
        refuse("be marked as occupied (only a reserved spot can be)");
    }

    public void completeParking() {
        refuse("be completed (only an occupied spot can be)");
    }

    public void startMaintenance() {
        refuse("be put into maintenance (only an available spot can be)");
    }

    public void finishMaintenance() {
        refuse("finish maintenance");
    }

    /** Only a spot with no customer attached may be deleted. */
    public boolean canBeDeleted() {
        return false;
    }

    protected void refuse(String action) {
        throw new InvalidStateTransitionException(
                "Spot " + spot.getSpotNumber() + " is " + getStatus().getDescription()
                        + ", so it cannot " + action + ".");
    }
}
