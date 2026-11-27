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
 * The admin wants to see EVERY status change, so it records all of them
 * in the "Recent activity" log of the Admin dashboard.
 */
@Component
public class AdminDashboardObserver implements SpotObserver {

    private static final Logger log = LoggerFactory.getLogger(AdminDashboardObserver.class);
    private static final int MAX_ENTRIES = 50;

    private final List<ActivityEntry> recentActivity = new ArrayList<>();

    @Override
    public synchronized void update(ParkingSpot spot, SpotStatus previousStatus) {
        SpotStatus newStatus = spot.getStatus();
        String message = "Spot " + spot.getSpotNumber() + " changed from "
                + previousStatus.getLabel() + " to " + newStatus.getLabel();

        recentActivity.add(0, new ActivityEntry(LocalDateTime.now(), spot.getSpotNumber(),
                spot.getType().getLabel(), previousStatus.name(), newStatus.name(), message,
                "AdminDashboardObserver"));
        if (recentActivity.size() > MAX_ENTRIES) {
            recentActivity.remove(recentActivity.size() - 1);
        }
        log.info("Admin activity log updated: {}", message);
    }

    public synchronized List<ActivityEntry> getRecentActivity() {
        return List.copyOf(recentActivity);
    }
}
