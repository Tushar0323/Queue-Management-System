package com.tushar.queuemanagementsystem.admin.dto;

import com.tushar.queuemanagementsystem.domain.enums.QueuePriority;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;

import java.time.Instant;
import java.time.LocalDate;

public record CenterQueueEntryResponse(
        Long queueEntryId,
        String tokenNumber,
        Long centerId,
        String centerName,
        Long serviceId,
        String serviceName,
        Long userId,
        String userName,
        String userEmail,
        String queueKey,
        LocalDate queueDate,
        QueueStatus status,
        QueuePriority priority,
        int livePosition,
        Integer estimatedWaitMinutes,
        Instant enqueuedAt,
        Instant calledAt,
        Instant completedAt
) {
}
