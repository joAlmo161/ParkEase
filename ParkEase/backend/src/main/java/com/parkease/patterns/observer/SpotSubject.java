package com.parkease.patterns.observer;

import com.parkease.model.SpotStatus;

/** OBSERVER PATTERN - the Subject interface. Implemented by ParkingSpot. */
public interface SpotSubject {

    void registerObserver(SpotObserver observer);

    void removeObserver(SpotObserver observer);

    void notifyObservers(SpotStatus previousStatus);
}
