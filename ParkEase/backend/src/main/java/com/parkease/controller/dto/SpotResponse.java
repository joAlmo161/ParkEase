package com.parkease.controller.dto;

import com.parkease.model.ParkingSpot;

import java.util.List;

/** What the frontend receives for a parking spot (hides the internal state object and observer list). */
public record SpotResponse(
        Long id,
        String spotNumber,
        String type,
        String typeLabel,
        double hourlyPrice,
        double defaultHourlyPrice,
        String status,
        String statusLabel,
        List<String> features,
        boolean canBeDeleted,
        int observerCount) {

    public static SpotResponse from(ParkingSpot spot) {
        return new SpotResponse(spot.getId(), spot.getSpotNumber(), spot.getType().name(),
                spot.getType().getLabel(), spot.getHourlyPrice(), spot.getDefaultHourlyPrice(),
                spot.getStatus().name(), spot.getStatus().getLabel(), spot.getFeatures(),
                spot.canBeDeleted(), spot.getObserverCount());
    }
}
