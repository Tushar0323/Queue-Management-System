package com.tushar.queuemanagementsystem.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record QueueControlRequest(
        @NotBlank(message = "Queue key is required")
        String queueKey,
        String counterName
) {
}
