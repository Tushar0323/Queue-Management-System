package com.tushar.queuemanagementsystem.queue.dto;

import com.tushar.queuemanagementsystem.domain.enums.QueuePriority;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;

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
