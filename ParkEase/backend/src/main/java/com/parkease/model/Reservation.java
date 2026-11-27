package com.parkease.model;

import com.parkease.exception.InvalidRequestException;

import java.time.LocalDateTime;

/** A booking of one parking spot by one customer. Created by the BookingFacade. */
public class Reservation {

    private Long id;
    private final String customerName;
    private final Long spotId;
    private final String spotNumber;      // copied so history still shows it if the spot is deleted later
    private final ParkingType parkingType;
    private final LocalDateTime startTime;
    private final int hours;
    private final double hourlyRate;
    private final double totalPrice;
    private final boolean peakHour;
    private final String pricingStrategy;  // which Strategy produced the price
    private ReservationStatus status = ReservationStatus.ACTIVE;
    private final LocalDateTime createdAt;

    public Reservation(String customerName, ParkingSpot spot, LocalDateTime startTime, int hours,
                       double totalPrice, boolean peakHour, String pricingStrategy, LocalDateTime createdAt) {
        this.customerName = customerName;
        this.spotId = spot.getId();
        this.spotNumber = spot.getSpotNumber();
        this.parkingType = spot.getType();
        this.hourlyRate = spot.getHourlyPrice();
        this.startTime = startTime;
        this.hours = hours;
        this.totalPrice = totalPrice;
        this.peakHour = peakHour;
        this.pricingStrategy = pricingStrategy;
        this.createdAt = createdAt;
    }

    /** Throws a clear error if the reservation is not in the expected status. */
    public void requireStatus(ReservationStatus expected, String action) {
        if (status != expected) {
            throw new InvalidRequestException("Reservation " + getCode() + " is " + status
                    + " and cannot be " + action + ". It must be " + expected + ".");
        }
    }

    public String getCode() {
        return "R-" + id;
    }

    public LocalDateTime getEndTime() {
        return startTime.plusHours(hours);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public Long getSpotId() { return spotId; }
    public String getSpotNumber() { return spotNumber; }
    public ParkingType getParkingType() { return parkingType; }
    public LocalDateTime getStartTime() { return startTime; }
    public int getHours() { return hours; }
    public double getHourlyRate() { return hourlyRate; }
    public double getTotalPrice() { return totalPrice; }
    public boolean isPeakHour() { return peakHour; }
    public String getPricingStrategy() { return pricingStrategy; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
