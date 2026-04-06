package com.tushar.queuemanagementsystem.dtos.auth;

import com.tushar.queuemanagementsystem.model.enums.UserRole;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String phone,
        String fullName,
        UserRole role
) {
}


