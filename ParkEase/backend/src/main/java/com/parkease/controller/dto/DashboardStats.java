package com.parkease.controller.dto;

import java.util.Map;

/** Statistics calculated from the in-memory backend data. */
public record DashboardStats(
        int totalSpots,
        int availableSpots,
        int reservedSpots,
        int occupiedSpots,
        int maintenanceSpots,
        double occupancyRate,
        Map<String, Integer> spotsByType,
        Map<String, Integer> availableByType,
        int activeReservations,
        int completedReservations,
        int cancelledReservations,
        double completedRevenue) {
}
