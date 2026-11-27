package com.parkease.service;

import java.time.LocalDateTime;

/** A simulated notification (no real email or SMS is sent). */
public record Notification(long id, LocalDateTime time, String title, String message, String category) {
}
