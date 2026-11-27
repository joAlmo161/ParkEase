package com.parkease.controller.dto;

import java.time.LocalDateTime;

public record BookingRequest(Long spotId, Integer hours, LocalDateTime startTime) {
}
