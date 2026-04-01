package com.tushar.queuemanagementsystem.auth.dto;

import com.tushar.queuemanagementsystem.domain.enums.UserRole;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String phone,
        String fullName,
        UserRole role
) {
}
