package com.tushar.queuemanagementsystem.dtos.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAdminRequest(
        @NotBlank(message = "Full name is required")
        String fullName,
        @Email(message = "Valid email is required")
        @NotBlank(message = "Email is required")
        String email,
        @NotNull(message = "Center id is required")
        Long centerId,
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,
        String phone
) {
}


