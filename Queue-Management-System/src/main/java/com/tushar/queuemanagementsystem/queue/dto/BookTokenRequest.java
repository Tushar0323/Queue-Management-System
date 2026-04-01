package com.tushar.queuemanagementsystem.queue.dto;

import com.tushar.queuemanagementsystem.domain.enums.QueuePriority;
import jakarta.validation.constraints.NotNull;

public record BookTokenRequest(
        @NotNull(message = "Center id is required")
        Long centerId,
        @NotNull(message = "Service id is required")
        Long serviceId,
        Long slotId,
        QueuePriority priority
) {
}
