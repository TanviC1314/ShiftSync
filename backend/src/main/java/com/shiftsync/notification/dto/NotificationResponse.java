package com.shiftsync.notification.dto;

import com.shiftsync.notification.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String message,
        boolean read,
        Instant createdAt
) {
}
