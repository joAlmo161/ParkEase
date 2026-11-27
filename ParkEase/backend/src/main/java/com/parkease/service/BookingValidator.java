package com.parkease.service;

import com.parkease.controller.dto.BookingRequest;
import com.parkease.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Checks that a booking request makes sense before anything is changed. */
@Component
public class BookingValidator {

    public static final int MAX_HOURS = 24;
    public static final int MAX_DAYS_AHEAD = 7;

    public void validate(BookingRequest request) {
        if (request == null || request.spotId() == null) {
            throw new InvalidRequestException("Please choose a parking spot.");
        }
        if (request.hours() == null || request.hours() < 1 || request.hours() > MAX_HOURS) {
            throw new InvalidRequestException("Duration must be between 1 and " + MAX_HOURS + " hours.");
        }
        if (request.startTime() == null) {
            throw new InvalidRequestException("Please choose a start time.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (request.startTime().isBefore(now.minusMinutes(15))) {
            throw new InvalidRequestException("Start time cannot be in the past.");
        }
        if (request.startTime().isAfter(now.plusDays(MAX_DAYS_AHEAD))) {
            throw new InvalidRequestException("Bookings can be made at most " + MAX_DAYS_AHEAD + " days ahead.");
        }
    }
}
