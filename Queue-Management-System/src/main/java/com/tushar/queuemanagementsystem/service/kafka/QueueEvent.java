package com.tushar.queuemanagementsystem.service.kafka;

import java.time.Instant;

public record QueueEvent(
        QueueEventType eventType,
        Long queueEntryId,
        Long centerId,
        Long serviceId,
        Long userId,
        String userPhone,
        String tokenNumber,
        String queueKey,
        Instant happenedAt
) {
}


