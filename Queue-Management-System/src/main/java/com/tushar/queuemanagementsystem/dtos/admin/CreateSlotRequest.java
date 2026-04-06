package com.tushar.queuemanagementsystem.dtos.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateSlotRequest(
        @NotNull(message = "Service id is required")
        Long serviceId,
        @NotNull(message = "Slot date is required")
        LocalDate slotDate,
        @NotNull(message = "Start time is required")
        LocalTime startTime,
        @NotNull(message = "End time is required")
        LocalTime endTime,
        @Min(value = 1, message = "Capacity should be >= 1")
        int capacity
) {
}


