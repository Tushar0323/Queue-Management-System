package com.tushar.queuemanagementsystem.dtos.queue;

import com.tushar.queuemanagementsystem.model.enums.QueuePriority;
import com.tushar.queuemanagementsystem.model.enums.QueueStatus;

import java.time.Instant;
import java.time.LocalDate;

public record RecentTicketResponse(
        Long queueEntryId,
        String tokenNumber,
        String queueKey,
        String bookingKey,
        String centerName,
        String serviceName,
        LocalDate queueDate,
        QueueStatus status,
        QueuePriority priority,
        int livePosition,
        Integer estimatedWaitMinutes,
        Instant enqueuedAt
) {
}


