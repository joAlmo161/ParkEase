package com.parkease.patterns.factory;

import com.parkease.exception.InvalidRequestException;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;

/**
 * FACTORY METHOD PATTERN - the Creator.
 *
 * The parent class owns the creation WORKFLOW (validate, build, set number, set price).
 * Each subclass owns ONE decision: which concrete ParkingSpot to instantiate,
 * by overriding the factory method createSpot().
 *
 * Adding a new spot type = one new product class + one new creator subclass.
 * No existing service or controller has to change.
 */
public abstract class ParkingSpotCreator {

    /** The FACTORY METHOD. Subclasses decide which ParkingSpot class to create. */
    protected abstract ParkingSpot createSpot();

    /** Which type this creator produces (used to pick the right creator). */
    public abstract ParkingType getType();

    /** The fixed creation workflow, shared by all spot types. */
    public ParkingSpot createParkingSpot(String spotNumber, Double customHourlyPrice) {
        String number = normaliseSpotNumber(spotNumber);

        ParkingSpot spot = createSpot();          // <-- the subclass's decision
        spot.setSpotNumber(number);
        spot.setHourlyPrice(customHourlyPrice != null
                ? validatePrice(customHourlyPrice)
                : spot.getDefaultHourlyPrice());
        return spot;                              // new spots always start in AvailableState
    }

    public static String normaliseSpotNumber(String spotNumber) {
        if (spotNumber == null || spotNumber.isBlank()) {
            throw new InvalidRequestException("Spot number is required.");
        }
        String number = spotNumber.trim().toUpperCase();
        if (!number.matches("[A-Z][0-9]{2}")) {
            throw new InvalidRequestException("Spot number must be one letter followed by two digits, e.g. A01.");
        }
        return number;
    }

    public static double validatePrice(double price) {
        if (price <= 0 || price > 500) {
            throw new InvalidRequestException("Hourly price must be between 1 and 500 SAR.");
        }
        return price;
    }
}
