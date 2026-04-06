package com.tushar.queuemanagementsystem.dtos.admin;

import com.tushar.queuemanagementsystem.model.enums.UserRole;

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


