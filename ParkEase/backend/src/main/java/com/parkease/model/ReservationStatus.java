package com.parkease.model;

public enum ReservationStatus {
    ACTIVE,      // booked, driver has not arrived yet  (spot is Reserved)
    CHECKED_IN,  // driver arrived                      (spot is Occupied)
    COMPLETED,   // parking finished                    (spot is Available again)
    CANCELLED    // cancelled before arrival            (spot is Available again)
}
