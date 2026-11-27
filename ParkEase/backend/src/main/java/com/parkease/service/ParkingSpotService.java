package com.parkease.service;

import com.parkease.exception.InvalidRequestException;
import com.parkease.exception.InvalidStateTransitionException;
import com.parkease.exception.NotFoundException;
import com.parkease.model.ParkingSpot;
import com.parkease.model.ParkingType;
import com.parkease.model.SpotStatus;
import com.parkease.patterns.factory.ParkingSpotCreator;
import com.parkease.patterns.observer.SpotObserver;
import com.parkease.repository.ParkingSpotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Parking spot management: listing, creating (via Factory Method), editing, deleting, maintenance. */
@Service
public class ParkingSpotService {

    private static final Logger log = LoggerFactory.getLogger(ParkingSpotService.class);

    private final ParkingSpotRepository spotRepository;
    private final Map<ParkingType, ParkingSpotCreator> creators = new EnumMap<>(ParkingType.class);
    private final List<SpotObserver> observers;

    /** Spring injects every ParkingSpotCreator and every SpotObserver it finds. */
    public ParkingSpotService(ParkingSpotRepository spotRepository,
                              List<ParkingSpotCreator> creatorList,
                              List<SpotObserver> observers) {
        this.spotRepository = spotRepository;
        this.observers = observers;
        for (ParkingSpotCreator creator : creatorList) {
            creators.put(creator.getType(), creator);
        }
    }

    public List<ParkingSpot> getSpots(ParkingType type, SpotStatus status, Double maxPrice) {
        return spotRepository.findAll().stream()
                .filter(s -> type == null || s.getType() == type)
                .filter(s -> status == null || s.getStatus() == status)
                .filter(s -> maxPrice == null || s.getHourlyPrice() <= maxPrice)
                .toList();
    }

    public ParkingSpot getSpot(Long id) {
        return spotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Parking spot with id " + id + " was not found."));
    }

    /** FACTORY METHOD in use: the service never writes "new VipSpot()" - the creator does. */
    public synchronized ParkingSpot createSpot(ParkingType type, String spotNumber, Double hourlyPrice) {
        if (type == null) {
            throw new InvalidRequestException("Parking type is required.");
        }
        ensureNumberIsFree(ParkingSpotCreator.normaliseSpotNumber(spotNumber), null);

        ParkingSpotCreator creator = creators.get(type);
        ParkingSpot spot = creator.createParkingSpot(spotNumber, hourlyPrice);

        // OBSERVER: attach every observer to the new subject.
        observers.forEach(spot::registerObserver);
        spotRepository.save(spot);
        log.info("Created {} spot {} using {} ({} observers registered)",
                type, spot.getSpotNumber(), creator.getClass().getSimpleName(), spot.getObserverCount());
        return spot;
    }

    public synchronized ParkingSpot updateSpot(Long id, String spotNumber, Double hourlyPrice) {
        ParkingSpot spot = getSpot(id);
        if (spotNumber != null) {
            String number = ParkingSpotCreator.normaliseSpotNumber(spotNumber);
            ensureNumberIsFree(number, id);
            spot.setSpotNumber(number);
        }
        if (hourlyPrice != null) {
            spot.setHourlyPrice(ParkingSpotCreator.validatePrice(hourlyPrice));
        }
        return spot;
    }

    public synchronized void deleteSpot(Long id) {
        ParkingSpot spot = getSpot(id);
        if (!spot.canBeDeleted()) {   // the current State decides
            throw new InvalidStateTransitionException("Spot " + spot.getSpotNumber() + " is "
                    + spot.getStatus().getDescription() + " and cannot be deleted. "
                    + "Only available or maintenance spots can be deleted.");
        }
        // OBSERVER: unregister observers so no "lapsed listener" is left behind.
        observers.forEach(spot::removeObserver);
        spotRepository.delete(id);
        log.info("Deleted spot {}", spot.getSpotNumber());
    }

    /** STATE: Available -> Maintenance. The state object refuses if not allowed. */
    public synchronized ParkingSpot startMaintenance(Long id) {
        ParkingSpot spot = getSpot(id);
        spot.startMaintenance();
        return spot;
    }

    /** STATE: Maintenance -> Available. */
    public synchronized ParkingSpot finishMaintenance(Long id) {
        ParkingSpot spot = getSpot(id);
        spot.finishMaintenance();
        return spot;
    }

    private void ensureNumberIsFree(String number, Long ownId) {
        spotRepository.findBySpotNumber(number)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Spot number " + number + " is already in use.");
                });
    }
}
