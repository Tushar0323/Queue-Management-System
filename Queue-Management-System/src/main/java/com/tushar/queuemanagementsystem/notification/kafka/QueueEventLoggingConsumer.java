package com.tushar.queuemanagementsystem.notification.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class QueueEventLoggingConsumer {

    private static final Logger log = LoggerFactory.getLogger(QueueEventLoggingConsumer.class);

    @KafkaListener(topics = "${app.kafka.queue-events-topic}", groupId = "qms-logging")
    public void consume(QueueEvent event) {
        log.info("[QUEUE_EVENT] type={} token={} queueEntryId={} queueKey={} at={}",
                event.eventType(),
                event.tokenNumber(),
                event.queueEntryId(),
                event.queueKey(),
                event.happenedAt());
    }
}
