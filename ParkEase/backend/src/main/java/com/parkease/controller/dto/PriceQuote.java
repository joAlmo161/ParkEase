package com.parkease.controller.dto;

import java.time.LocalDateTime;

/** The price breakdown the customer sees BEFORE confirming a booking. All amounts in SAR. */
public record PriceQuote(
        Long spotId,
        String spotNumber,
        String parkingType,
        double hourlyRate,
        int hours,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean peakHour,
        double baseAmount,
        double peakSurcharge,
        double totalPrice,
        String strategyName,
        String strategyDescription) {
}
