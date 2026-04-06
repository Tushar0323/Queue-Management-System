package com.tushar.queuemanagementsystem.dtos.admin;

import com.tushar.queuemanagementsystem.model.enums.CenterType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCenterRequest(
        @NotBlank(message = "Center name is required")
        String name,
        @NotNull(message = "Center type is required")
        CenterType type,
        @NotBlank(message = "Address is required")
        String address
) {
}


