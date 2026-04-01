package com.tushar.queuemanagementsystem.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.tushar.queuemanagementsystem.queue.dto.QueueStatusResponse;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastQueueUpdate(Long centerId, QueueStatusResponse payload) {
        messagingTemplate.convertAndSend("/topic/queue/" + centerId, payload);
    }

    public void sendNearTurnNotification(Long userId, QueueStatusResponse payload) {
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), "/queue/turn-near", payload);
        log.info("Near-turn notification for userId={}, token={}", userId, payload.tokenNumber());
    }
}
