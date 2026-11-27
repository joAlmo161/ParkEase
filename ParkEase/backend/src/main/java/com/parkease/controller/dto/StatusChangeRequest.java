package com.parkease.controller.dto;

public record StatusChangeRequest(SpotAction action) {

    /** The status actions an admin can request. Whether they are allowed is decided by the State objects. */
    public enum SpotAction {
        START_MAINTENANCE,
        FINISH_MAINTENANCE,
        CONFIRM_ARRIVAL,
        COMPLETE_PARKING
    }
}
