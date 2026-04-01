package com.tushar.queuemanagementsystem.notification.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.tushar.queuemanagementsystem.notification.MockSmsService;

@Component
public class QueueEventNotificationConsumer {

    private final MockSmsService mockSmsService;

    public QueueEventNotificationConsumer(MockSmsService mockSmsService) {
        this.mockSmsService = mockSmsService;
    }

    @KafkaListener(topics = "${app.kafka.queue-events-topic}", groupId = "qms-notifications")
    public void consume(QueueEvent event) {
        String message = switch (event.eventType()) {
            case TOKEN_CREATED -> "Token " + event.tokenNumber() + " booked successfully.";
            case TOKEN_CALLED -> "Token " + event.tokenNumber() + " is now called. Please proceed to the counter.";
            case TOKEN_COMPLETED -> "Token " + event.tokenNumber() + " has been completed.";
        };

        if (event.userPhone() != null && !event.userPhone().isBlank()) {
            mockSmsService.sendQueueEvent(event.userPhone(), message);
        }
    }
}
