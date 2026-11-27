package com.parkease.repository;

import com.parkease.model.Reservation;
import com.parkease.model.ReservationStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** In-memory storage for reservations (an ArrayList). Data resets when the backend restarts. */
@Repository
public class ReservationRepository {

    private final List<Reservation> reservations = new ArrayList<>();
    private long nextId = 1001;

    public synchronized Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            reservation.setId(nextId++);
            reservations.add(reservation);
        }
        return reservation;
    }

    public synchronized Optional<Reservation> findById(Long id) {
        return reservations.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    /** Newest first. */
    public synchronized List<Reservation> findAll() {
        List<Reservation> all = new ArrayList<>(reservations);
        all.sort(Comparator.comparing(Reservation::getCreatedAt).reversed());
        return all;
    }

    public synchronized Optional<Reservation> findBySpotAndStatus(Long spotId, ReservationStatus status) {
        return reservations.stream()
                .filter(r -> r.getSpotId().equals(spotId) && r.getStatus() == status)
                .findFirst();
    }
}
