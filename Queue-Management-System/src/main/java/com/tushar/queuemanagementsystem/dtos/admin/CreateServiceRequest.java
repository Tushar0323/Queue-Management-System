package com.tushar.queuemanagementsystem.dtos.admin;

import com.tushar.queuemanagementsystem.model.enums.CenterType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateServiceRequest(
        @NotNull(message = "Service domain/type is required")
        CenterType centerType,
        @NotBlank(message = "Service name is required")
        String name,
        @NotBlank(message = "Service code is required")
        String code,
        @Min(value = 1, message = "Average service minutes should be >= 1")
        int averageServiceMinutes,
        @Min(value = 1, message = "Counter count should be >= 1")
        int counters
) {
}


