package com.parkease.model;

/** The four kinds of parking spot ParkEase offers. */
public enum ParkingType {
    REGULAR("Regular"),
    VIP("VIP"),
    EV("Electric Vehicle"),
    ACCESSIBLE("Accessible");

    private final String label;

    ParkingType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
