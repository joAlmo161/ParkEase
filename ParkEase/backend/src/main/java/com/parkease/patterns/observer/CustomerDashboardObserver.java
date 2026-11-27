package com.parkease.patterns.observer;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER PATTERN - Concrete Observer.
 * Customers only care about AVAILABILITY: a spot that becomes free or stops being free.
 * Other changes (e.g. Reserved -> Occupied) are ignored. This shows that each observer
 * reacts to the same notification in its own way.
 */
@Component
public class CustomerDashboardObserver implements SpotObserver {

    private static final Logger log = LoggerFactory.getLogger(CustomerDashboardObserver.class);
    private static final int MAX_ENTRIES = 30;

    private final List<ActivityEntry> availabilityUpdates = new ArrayList<>();

    @Override
    public synchronized void update(ParkingSpot spot, SpotStatus previousStatus) {
        SpotStatus newStatus = spot.getStatus();
        boolean becameAvailable = newStatus == SpotStatus.AVAILABLE;
        boolean stoppedBeingAvailable = previousStatus == SpotStatus.AVAILABLE;
        if (!becameAvailable && !stoppedBeingAvailable) {
            return; // not interesting for customers
        }

        String message = becameAvailable
                ? spot.getType().getLabel() + " spot " + spot.getSpotNumber() + " is now available"
                : spot.getType().getLabel() + " spot " + spot.getSpotNumber() + " is no longer available";

        availabilityUpdates.add(0, new ActivityEntry(LocalDateTime.now(), spot.getSpotNumber(),
                spot.getType().getLabel(), previousStatus.name(), newStatus.name(), message,
                "CustomerDashboardObserver"));
        if (availabilityUpdates.size() > MAX_ENTRIES) {
            availabilityUpdates.remove(availabilityUpdates.size() - 1);
        }
        log.info("Customer availability feed updated: {}", message);
    }

    public synchronized List<ActivityEntry> getAvailabilityUpdates() {
        return List.copyOf(availabilityUpdates);
    }
}
