package com.parkease.patterns.observer;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;

/**
 * OBSERVER PATTERN - the Observer interface.
 * The subject passes itself (pull: observers read what they need, e.g. spot.getStatus())
 * plus the previous status, which the spot no longer knows after the change.
 */
public interface SpotObserver {

    void update(ParkingSpot spot, SpotStatus previousStatus);
}
