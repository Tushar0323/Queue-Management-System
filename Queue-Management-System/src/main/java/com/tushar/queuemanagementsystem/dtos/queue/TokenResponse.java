package com.tushar.queuemanagementsystem.dtos.queue;

import com.tushar.queuemanagementsystem.model.enums.QueueStatus;

import java.time.Instant;

public record TokenResponse(
        Long queueEntryId,
        String tokenNumber,
        String queueKey,
        String bookingKey,
        QueueStatus status,
        int position,
        int estimatedWaitMinutes,
        Instant enqueuedAt
) {
}


