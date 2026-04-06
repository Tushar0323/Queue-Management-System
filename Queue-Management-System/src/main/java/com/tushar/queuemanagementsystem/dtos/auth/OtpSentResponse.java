package com.tushar.queuemanagementsystem.dtos.auth;

public record OtpSentResponse(
        String phone,
        int expiresInSeconds,
        int maxAttemptsPerWindow,
        String message
) {
}


