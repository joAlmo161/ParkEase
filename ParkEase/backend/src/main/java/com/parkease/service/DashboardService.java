package com.parkease.service;

import com.parkease.controller.dto.DashboardStats;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import com.parkease.model.Reservation;
import com.parkease.model.ReservationStatus;
import com.parkease.model.SpotStatus;
import com.parkease.repository.ParkingSpotRepository;
import com.parkease.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Calculates the dashboard numbers from the real in-memory data. */
@Service
public class DashboardService {

    private final ParkingSpotRepository spotRepository;
    private final ReservationRepository reservationRepository;

    public DashboardService(ParkingSpotRepository spotRepository, ReservationRepository reservationRepository) {
        this.spotRepository = spotRepository;
        this.reservationRepository = reservationRepository;
    }

    public DashboardStats getStats() {
        List<ParkingSpot> spots = spotRepository.findAll();
        List<Reservation> reservations = reservationRepository.findAll();

        Map<String, Integer> byType = new LinkedHashMap<>();
        Map<String, Integer> availableByType = new LinkedHashMap<>();
        for (ParkingType type : ParkingType.values()) {
            byType.put(type.name(), (int) spots.stream().filter(s -> s.getType() == type).count());
            availableByType.put(type.name(), (int) spots.stream()
                    .filter(s -> s.getType() == type && s.getStatus() == SpotStatus.AVAILABLE).count());
        }

        int total = spots.size();
        int reserved = countSpots(spots, SpotStatus.RESERVED);
        int occupied = countSpots(spots, SpotStatus.OCCUPIED);
        double occupancy = total == 0 ? 0 : Math.round((reserved + occupied) * 1000.0 / total) / 10.0;

        double revenue = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.COMPLETED)
                .mapToDouble(Reservation::getTotalPrice).sum();

        return new DashboardStats(total, countSpots(spots, SpotStatus.AVAILABLE), reserved, occupied,
                countSpots(spots, SpotStatus.MAINTENANCE), occupancy, byType, availableByType,
                countReservations(reservations, ReservationStatus.ACTIVE)
                        + countReservations(reservations, ReservationStatus.CHECKED_IN),
                countReservations(reservations, ReservationStatus.COMPLETED),
                countReservations(reservations, ReservationStatus.CANCELLED),
                Math.round(revenue * 100.0) / 100.0);
    }

    private int countSpots(List<ParkingSpot> spots, SpotStatus status) {
        return (int) spots.stream().filter(s -> s.getStatus() == status).count();
    }

    private int countReservations(List<Reservation> reservations, ReservationStatus status) {
        return (int) reservations.stream().filter(r -> r.getStatus() == status).count();
    }
}
