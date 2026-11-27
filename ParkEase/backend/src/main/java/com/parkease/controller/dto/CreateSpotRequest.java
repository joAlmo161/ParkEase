package com.parkease.controller.dto;

import com.parkease.model.ParkingType;

/** hourlyPrice is optional: if empty, the spot type's default price is used. */
public record CreateSpotRequest(ParkingType type, String spotNumber, Double hourlyPrice) {
}
