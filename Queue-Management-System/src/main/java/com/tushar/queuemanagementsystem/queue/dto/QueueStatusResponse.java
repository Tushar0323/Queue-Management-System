package com.tushar.queuemanagementsystem.queue.dto;

import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;

public record QueueStatusResponse(
        Long queueEntryId,
        String tokenNumber,
        String queueKey,
        String bookingKey,
        int position,
        int totalInQueue,
        int estimatedWaitMinutes,
        QueueStatus status,
        boolean nearTurn
) {
}
