package com.tushar.queuemanagementsystem.notification.kafka;

import java.time.Instant;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.tushar.queuemanagementsystem.config.AppProperties;
import com.tushar.queuemanagementsystem.domain.entity.QueueEntry;

@Service
public class QueueEventPublisher {

    private final KafkaTemplate<String, QueueEvent> kafkaTemplate;
    private final AppProperties appProperties;

    public QueueEventPublisher(KafkaTemplate<String, QueueEvent> kafkaTemplate, AppProperties appProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.appProperties = appProperties;
    }

    public void publish(QueueEventType eventType, QueueEntry entry) {
        QueueEvent event = new QueueEvent(
                eventType,
                entry.getId(),
                entry.getCenter().getId(),
                entry.getService().getId(),
                entry.getUser().getId(),
                entry.getUser().getPhone(),
                entry.getTokenNumber(),
                entry.getQueueKey(),
                Instant.now()
        );

        kafkaTemplate.send(appProperties.getKafka().getQueueEventsTopic(), entry.getQueueKey(), event);
    }
}
