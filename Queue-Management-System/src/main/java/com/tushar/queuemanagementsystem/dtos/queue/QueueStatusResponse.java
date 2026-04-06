package com.tushar.queuemanagementsystem.dtos.queue;

import com.tushar.queuemanagementsystem.model.enums.QueueStatus;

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


