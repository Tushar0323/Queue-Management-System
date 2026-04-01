package com.tushar.queuemanagementsystem.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MockSmsService {

    private static final Logger log = LoggerFactory.getLogger(MockSmsService.class);

    public void sendOtp(String phone, String otp) {
        log.info("[MOCK_SMS] Sending OTP {} to +91{}", otp, phone);
    }

    public void sendQueueEvent(String phone, String message) {
        log.info("[MOCK_SMS] To +91{}: {}", phone, message);
    }
}
