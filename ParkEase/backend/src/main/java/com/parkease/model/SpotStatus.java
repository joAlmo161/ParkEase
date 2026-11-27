package com.parkease.model;

/**
 * The status values a parking spot can report.
 * NOTE: this enum is only a label for display and filtering.
 * The BEHAVIOUR of each status lives in the State classes (com.parkease.patterns.state).
 */
public enum SpotStatus {
    AVAILABLE("Available", "available"),
    RESERVED("Reserved", "reserved"),
    OCCUPIED("Occupied", "occupied"),
    MAINTENANCE("Maintenance", "under maintenance");

    private final String label;
    private final String description;

    SpotStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    /** Used in sentences, e.g. "Spot D02 is under maintenance". */
    public String getDescription() {
        return description;
    }
}
