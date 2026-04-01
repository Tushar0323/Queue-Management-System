package com.tushar.queuemanagementsystem.admin.dto;

import com.tushar.queuemanagementsystem.domain.enums.UserRole;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Long centerId,
        UserRole role,
        boolean enabled
) {
}
