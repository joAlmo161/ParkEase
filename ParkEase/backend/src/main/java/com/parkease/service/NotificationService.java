package com.parkease.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Simulated notification sender. Messages are kept in memory (for the bell icon)
 * and printed to the console. Used by the BookingFacade and the NotificationObserver.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final int MAX_NOTIFICATIONS = 50;

    private final List<Notification> notifications = new ArrayList<>();
    private long nextId = 1;

    public synchronized void send(String title, String message, String category) {
        notifications.add(0, new Notification(nextId++, LocalDateTime.now(), title, message, category));
        if (notifications.size() > MAX_NOTIFICATIONS) {
            notifications.remove(notifications.size() - 1);
        }
        log.info("Notification sent: {} - {}", title, message);
    }

    public synchronized List<Notification> getNotifications() {
        return List.copyOf(notifications);
    }
}
