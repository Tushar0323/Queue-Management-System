package com.tushar.queuemanagementsystem.queue.dto;

import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;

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
