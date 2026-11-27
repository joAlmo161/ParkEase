package com.parkease.patterns.observer;

import com.parkease.model.ParkingSpot;
import com.parkease.model.SpotStatus;
import com.parkease.service.NotificationService;
import org.springframework.stereotype.Component;

/**
 * OBSERVER PATTERN - Concrete Observer.
 * Turns every status change into a notification (simulated: shown in the
 * notification bell and printed to the console - no real email/SMS is sent).
 */
@Component
public class NotificationObserver implements SpotObserver {

    private final NotificationService notificationService;

    public NotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void update(ParkingSpot spot, SpotStatus previousStatus) {
        notificationService.send("Spot " + spot.getSpotNumber() + " is now " + spot.getStatus().getLabel(),
                spot.getType().getLabel() + " spot " + spot.getSpotNumber() + " moved from "
                        + previousStatus.getLabel() + " to " + spot.getStatus().getLabel() + ".",
                "STATUS");
    }
}
