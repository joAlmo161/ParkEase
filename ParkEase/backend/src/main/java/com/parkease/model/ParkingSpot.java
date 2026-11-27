package com.parkease.model;

import com.parkease.patterns.observer.SpotObserver;
import com.parkease.patterns.observer.SpotSubject;
import com.parkease.patterns.state.AvailableState;
import com.parkease.patterns.state.SpotState;

import java.util.ArrayList;
import java.util.List;

/**
 * A parking spot. This class plays a role in THREE design patterns:
 *
 *  1. FACTORY METHOD - it is the abstract PRODUCT.
 *     Concrete products: RegularSpot, VipSpot, EvSpot, AccessibleSpot.
 *     They are only created by the ParkingSpotCreator subclasses.
 *
 *  2. STATE - it is the CONTEXT.
 *     It holds the current SpotState and DELEGATES every status action to it.
 *     Notice there is no if/switch on the status anywhere in this class.
 *
 *  3. OBSERVER - it is the SUBJECT.
 *     It keeps a List of SpotObservers and notifies them AFTER its status changes.
 *     It never knows which concrete observers are listening.
 */
public abstract class ParkingSpot implements SpotSubject {

    private Long id;
    private String spotNumber;
    private double hourlyPrice;

    // State pattern: every new spot starts in the Available state.
    private SpotState state = new AvailableState(this);

    // Observer pattern: the subject only knows the SpotObserver interface.
    private final List<SpotObserver> observers = new ArrayList<>();

    // ---------- Factory Method: each concrete product answers these ----------

    public abstract ParkingType getType();

    public abstract double getDefaultHourlyPrice();

    public abstract List<String> getFeatures();

    // ---------- State pattern: the context just delegates to its current state ----------

    public void reserve() {
        state.reserve();
    }

    public void cancelReservation() {
        state.cancelReservation();
    }

    public void confirmArrival() {
        state.confirmArrival();
    }

    public void completeParking() {
        state.completeParking();
    }

    public void startMaintenance() {
        state.startMaintenance();
    }

    public void finishMaintenance() {
        state.finishMaintenance();
    }

    public boolean canBeDeleted() {
        return state.canBeDeleted();
    }

    public SpotStatus getStatus() {
        return state.getStatus();
    }

    /** Called by the State objects to move this spot to its next state. */
    public void setState(SpotState newState) {
        SpotStatus previousStatus = state.getStatus();
        this.state = newState;            // 1. change the state first ...
        notifyObservers(previousStatus);  // 2. ... THEN notify the observers
    }

    // ---------- Observer pattern: Subject methods ----------

    @Override
    public void registerObserver(SpotObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(SpotObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(SpotStatus previousStatus) {
        for (SpotObserver observer : List.copyOf(observers)) {
            observer.update(this, previousStatus);   // no concrete observer names here
        }
    }

    public int getObserverCount() {
        return observers.size();
    }

    // ---------- Plain getters / setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSpotNumber() {
        return spotNumber;
    }

    public void setSpotNumber(String spotNumber) {
        this.spotNumber = spotNumber;
    }

    public double getHourlyPrice() {
        return hourlyPrice;
    }

    public void setHourlyPrice(double hourlyPrice) {
        this.hourlyPrice = hourlyPrice;
    }
}
