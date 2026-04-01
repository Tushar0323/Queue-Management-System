package com.tushar.queuemanagementsystem.auth.dto;

public record OtpSentResponse(
        String phone,
        int expiresInSeconds,
        int maxAttemptsPerWindow,
        String message
) {
}
