package com.parkease.patterns.observer;

import java.time.LocalDateTime;

/** One line recorded by an observer, shown on the dashboards. */
public record ActivityEntry(
        LocalDateTime time,
        String spotNumber,
        String parkingType,
        String fromStatus,
        String toStatus,
        String message,
        String recordedBy) {
}
