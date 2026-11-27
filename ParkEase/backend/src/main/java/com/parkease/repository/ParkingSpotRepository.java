package com.parkease.repository;

import com.parkease.model.ParkingSpot;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory storage for parking spots (a HashMap). Data resets when the backend restarts. */
@Repository
public class ParkingSpotRepository {

    private final Map<Long, ParkingSpot> spots = new HashMap<>();
    private long nextId = 1;

    public synchronized ParkingSpot save(ParkingSpot spot) {
        if (spot.getId() == null) {
            spot.setId(nextId++);
        }
        spots.put(spot.getId(), spot);
        return spot;
    }

    public synchronized Optional<ParkingSpot> findById(Long id) {
        return Optional.ofNullable(spots.get(id));
    }

    public synchronized Optional<ParkingSpot> findBySpotNumber(String spotNumber) {
        return spots.values().stream().filter(s -> s.getSpotNumber().equalsIgnoreCase(spotNumber)).findFirst();
    }

    public synchronized List<ParkingSpot> findAll() {
        List<ParkingSpot> all = new ArrayList<>(spots.values());
        all.sort(Comparator.comparing(ParkingSpot::getSpotNumber));
        return all;
    }

    public synchronized void delete(Long id) {
        spots.remove(id);
    }
}
