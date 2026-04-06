package com.tushar.queuemanagementsystem.dtos.queue;

import com.tushar.queuemanagementsystem.model.enums.QueuePriority;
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


