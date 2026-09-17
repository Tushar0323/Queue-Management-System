package com.tushar.queuemanagementsystem.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tushar.queuemanagementsystem.common.ApiException;
import com.tushar.queuemanagementsystem.config.AppProperties;
import com.tushar.queuemanagementsystem.dtos.queue.BookTokenRequest;
import com.tushar.queuemanagementsystem.dtos.queue.QueueStatusResponse;
import com.tushar.queuemanagementsystem.dtos.queue.RecentTicketResponse;
import com.tushar.queuemanagementsystem.dtos.queue.TokenResponse;
import com.tushar.queuemanagementsystem.dtos.queue.WaitEstimateResponse;
import com.tushar.queuemanagementsystem.model.QueueControl;
import com.tushar.queuemanagementsystem.model.QueueEntry;
import com.tushar.queuemanagementsystem.model.QueueHistory;
import com.tushar.queuemanagementsystem.model.ServiceCenter;
import com.tushar.queuemanagementsystem.model.ServiceDefinition;
import com.tushar.queuemanagementsystem.model.Slot;
import com.tushar.queuemanagementsystem.model.UserAccount;
import com.tushar.queuemanagementsystem.model.enums.QueuePriority;
import com.tushar.queuemanagementsystem.model.enums.QueueStatus;
import com.tushar.queuemanagementsystem.model.enums.SlotStatus;
import com.tushar.queuemanagementsystem.repository.QueueControlRepository;
import com.tushar.queuemanagementsystem.repository.QueueEntryRepository;
import com.tushar.queuemanagementsystem.repository.QueueHistoryRepository;
import com.tushar.queuemanagementsystem.repository.RedisQueueStore;
import com.tushar.queuemanagementsystem.repository.ServiceCenterRepository;
import com.tushar.queuemanagementsystem.repository.ServiceDefinitionRepository;
import com.tushar.queuemanagementsystem.repository.SlotRepository;
import com.tushar.queuemanagementsystem.service.kafka.QueueEventPublisher;
import com.tushar.queuemanagementsystem.service.kafka.QueueEventType;

@Service
public class QueueService {

    private final ServiceCenterRepository serviceCenterRepository;
    private final ServiceDefinitionRepository serviceDefinitionRepository;
    private final SlotRepository slotRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final QueueHistoryRepository queueHistoryRepository;
    private final QueueControlRepository queueControlRepository;
    private final RedisQueueStore redisQueueStore;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;
    private final QueueEventPublisher queueEventPublisher;
    private final AppProperties appProperties;

    public QueueService(ServiceCenterRepository serviceCenterRepository,
                        ServiceDefinitionRepository serviceDefinitionRepository,
                        SlotRepository slotRepository,
                        QueueEntryRepository queueEntryRepository,
                        QueueHistoryRepository queueHistoryRepository,
                        QueueControlRepository queueControlRepository,
                        RedisQueueStore redisQueueStore,
                        AnalyticsService analyticsService,
                        NotificationService notificationService,
                        QueueEventPublisher queueEventPublisher,
                        AppProperties appProperties) {
        this.serviceCenterRepository = serviceCenterRepository;
        this.serviceDefinitionRepository = serviceDefinitionRepository;
        this.slotRepository = slotRepository;
        this.queueEntryRepository = queueEntryRepository;
        this.queueHistoryRepository = queueHistoryRepository;
        this.queueControlRepository = queueControlRepository;
        this.redisQueueStore = redisQueueStore;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
        this.queueEventPublisher = queueEventPublisher;
        this.appProperties = appProperties;
    }

    @Transactional
    public TokenResponse bookToken(UserAccount user, BookTokenRequest request) {
        ServiceCenter center = serviceCenterRepository.findById(request.centerId())
                .orElseThrow(() -> new ApiException("Center not found"));
        ServiceDefinition service = serviceDefinitionRepository.findById(request.serviceId())
                .orElseThrow(() -> new ApiException("Service not found"));

        if (!service.getCenter().getId().equals(center.getId())) {
            throw new ApiException("Service does not belong to selected center");
        }

        Slot slot = null;
        if (request.slotId() != null) {
            slot = slotRepository.findForUpdate(request.slotId())
                    .orElseThrow(() -> new ApiException("Slot not found"));
            if (slot.getStatus() != SlotStatus.OPEN || !slot.hasCapacity()) {
                throw new ApiException("Selected slot is full or closed");
            }
            slot.incrementBookedCount();
            slotRepository.save(slot);
        }

        String queueKey = buildQueueKey(center.getId(), service.getId(), LocalDate.now());
        validateQueueNotPaused(queueKey);

        QueueEntry entry = new QueueEntry();
        entry.setUser(user);
        entry.setCenter(center);
        entry.setService(service);
        entry.setSlot(slot);
        entry.setStatus(QueueStatus.WAITING);
        entry.setPriority(request.priority() == null ? QueuePriority.NORMAL : request.priority());
        entry.setQueueDate(LocalDate.now());
        entry.setQueueKey(queueKey);

        // Use max ID for atomic serial generation instead of count (prevents race condition)
        // This ensures each token gets a unique serial number even with concurrent requests
        long maxId = queueEntryRepository
                .findMaxIdByQueueKeyAndDate(queueKey, LocalDate.now())
                .orElse(0L);
        int serial = (int) ((maxId % 999) + 1);
        entry.setTokenNumber(service.getCode() + "-" + String.format("%03d", serial));

        entry = queueEntryRepository.save(entry);
        redisQueueStore.enqueue(queueKey, entry.getId(), entry.getPriority() == QueuePriority.PRIORITY);

        int position = redisQueueStore.getPosition(queueKey, entry.getId());
        int estimate = analyticsService.estimateWaitMinutes(queueKey, service, position);
        entry.setEstimatedWaitMinutes(estimate);
        queueEntryRepository.save(entry);

        saveHistory(entry, QueueStatus.WAITING, "Token booked");
        publishQueueState(queueKey);
        queueEventPublisher.publish(QueueEventType.TOKEN_CREATED, entry);

        return new TokenResponse(
            entry.getId(),
            entry.getTokenNumber(),
            queueKey,
            buildBookingKey(entry),
            entry.getStatus(),
            position,
            estimate,
            entry.getEnqueuedAt()
        );
    }

    @Transactional
    public QueueStatusResponse getQueueStatus(Long queueEntryId) {
        QueueEntry entry = queueEntryRepository.findById(queueEntryId)
                .orElseThrow(() -> new ApiException("Queue entry not found"));

        int position = entry.getStatus() == QueueStatus.WAITING
                ? redisQueueStore.getPosition(entry.getQueueKey(), entry.getId())
                : 0;

        int total = (int) redisQueueStore.size(entry.getQueueKey());
        int estimate = entry.getStatus() == QueueStatus.WAITING
                ? analyticsService.estimateWaitMinutes(entry.getQueueKey(), entry.getService(), Math.max(position, 1))
                : 0;

        return new QueueStatusResponse(
                entry.getId(),
                entry.getTokenNumber(),
                entry.getQueueKey(),
            buildBookingKey(entry),
                Math.max(position, 0),
                total,
                estimate,
                entry.getStatus(),
                position > 0 && position <= appProperties.getQueue().getNearThreshold()
        );
    }

    @Transactional
    public QueueStatusResponse callNext(String queueKey, String counterName) {
        validateQueueNotPaused(queueKey);
        Long nextId = redisQueueStore.dequeue(queueKey);
        if (nextId == null) {
            throw new ApiException("Queue is empty");
        }

        QueueEntry entry = queueEntryRepository.findById(nextId)
                .orElseThrow(() -> new ApiException("Queue entry not found"));
        entry.setStatus(QueueStatus.CALLED);
        entry.setCalledAt(Instant.now());
        entry.setCalledByCounter(counterName);
        queueEntryRepository.save(entry);
        saveHistory(entry, QueueStatus.CALLED, "Called to counter " + (counterName == null ? "DEFAULT" : counterName));
        queueEventPublisher.publish(QueueEventType.TOKEN_CALLED, entry);

        publishQueueState(queueKey);

        return new QueueStatusResponse(
                entry.getId(),
                entry.getTokenNumber(),
                queueKey,
            buildBookingKey(entry),
                0,
                (int) redisQueueStore.size(queueKey),
                0,
                entry.getStatus(),
                true
        );
    }

    @Transactional
    public void markCompleted(Long queueEntryId) {
        QueueEntry entry = queueEntryRepository.findById(queueEntryId)
                .orElseThrow(() -> new ApiException("Queue entry not found"));
        entry.setStatus(QueueStatus.COMPLETED);
        entry.setCompletedAt(Instant.now());
        queueEntryRepository.save(entry);
        saveHistory(entry, QueueStatus.COMPLETED, "Service completed");
        queueEventPublisher.publish(QueueEventType.TOKEN_COMPLETED, entry);

        if (entry.getCalledAt() != null) {
            long serviceSeconds = Math.max(1, entry.getCompletedAt().getEpochSecond() - entry.getCalledAt().getEpochSecond());
            analyticsService.recordServiceCompletion(entry.getService().getId(), serviceSeconds / 60.0);
        }
    }

    @Transactional
    public void pauseQueue(String queueKey) {
        QueueControl control = queueControlRepository.findByQueueKey(queueKey).orElseGet(QueueControl::new);
        control.setQueueKey(queueKey);
        control.setPaused(true);
        queueControlRepository.save(control);
    }

    @Transactional
    public void resumeQueue(String queueKey) {
        QueueControl control = queueControlRepository.findByQueueKey(queueKey).orElseGet(QueueControl::new);
        control.setQueueKey(queueKey);
        control.setPaused(false);
        queueControlRepository.save(control);
    }

    public WaitEstimateResponse estimate(String queueKey) {
        Long serviceId = extractServiceId(queueKey);
        ServiceDefinition service = serviceDefinitionRepository.findById(serviceId)
                .orElseThrow(() -> new ApiException("Service not found for queue key"));
        return analyticsService.queueEstimate(queueKey, service);
    }

    @Transactional(readOnly = true)
    public List<RecentTicketResponse> recentTickets(UserAccount user, int days, int limit) {
        int safeDays = Math.min(Math.max(days, 1), 30);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        LocalDate fromDate = LocalDate.now().minusDays(safeDays - 1L);

        // Use JOIN FETCH to prevent N+1 queries when accessing center and service names
        return queueEntryRepository
            .findByUserIdAndQueueDateGreaterThanEqualWithJoin(
                user.getId(),
                fromDate,
                PageRequest.of(0, safeLimit)
            )
            .stream()
            .map(entry -> new RecentTicketResponse(
                entry.getId(),
                entry.getTokenNumber(),
                entry.getQueueKey(),
                buildBookingKey(entry),
                entry.getCenter().getName(),
                entry.getService().getName(),
                entry.getQueueDate(),
                entry.getStatus(),
                entry.getPriority(),
                entry.getStatus() == QueueStatus.WAITING
                    ? Math.max(redisQueueStore.getPosition(entry.getQueueKey(), entry.getId()), 0)
                    : 0,
                entry.getEstimatedWaitMinutes(),
                entry.getEnqueuedAt()
            ))
            .toList();
    }

    private Long extractServiceId(String queueKey) {
        String[] parts = queueKey.split(":");
        if (parts.length < 2) {
            throw new ApiException("Invalid queue key format");
        }
        try {
            return Long.parseLong(parts[1]);
        } catch (NumberFormatException ex) {
            throw new ApiException("Invalid queue key format");
        }
    }

    private void publishQueueState(String queueKey) {
        List<Long> ids = redisQueueStore.readAllIds(queueKey);
        if (ids.isEmpty()) {
            return;
        }

        // Use JOIN FETCH to prevent N+1 queries when accessing center, service, and user
        Map<Long, QueueEntry> entryMap = queueEntryRepository.findByIdsWithJoin(ids).stream()
                .collect(Collectors.toMap(QueueEntry::getId, q -> q));

        List<QueueEntry> ordered = ids.stream()
                .map(entryMap::get)
                .filter(e -> e != null && e.getStatus() == QueueStatus.WAITING)
                .toList();

        for (int i = 0; i < ordered.size(); i++) {
            QueueEntry entry = ordered.get(i);
            int position = i + 1;
            int estimate = analyticsService.estimateWaitMinutes(queueKey, entry.getService(), position);
            entry.setEstimatedWaitMinutes(estimate);

            QueueStatusResponse status = new QueueStatusResponse(
                    entry.getId(),
                    entry.getTokenNumber(),
                    queueKey,
                    buildBookingKey(entry),
                    position,
                    ordered.size(),
                    estimate,
                    entry.getStatus(),
                    position <= appProperties.getQueue().getNearThreshold()
            );
            notificationService.broadcastQueueUpdate(entry.getCenter().getId(), status);

            if (status.nearTurn() && !entry.isNearNotificationSent()) {
                notificationService.sendNearTurnNotification(entry.getUser().getId(), status);
                entry.setNearNotificationSent(true);
            }
        }
        queueEntryRepository.saveAll(ordered);
    }

    private void validateQueueNotPaused(String queueKey) {
        boolean paused = queueControlRepository.findByQueueKey(queueKey)
                .map(QueueControl::isPaused)
                .orElse(false);
        if (paused) {
            throw new ApiException("Queue is currently paused");
        }
    }

    private void saveHistory(QueueEntry entry, QueueStatus status, String remarks) {
        QueueHistory history = new QueueHistory();
        history.setQueueEntry(entry);
        history.setStatus(status);
        history.setRemarks(remarks);
        queueHistoryRepository.save(history);
    }

    public String buildQueueKey(Long centerId, Long serviceId, LocalDate date) {
        return centerId + ":" + serviceId + ":" + date;
    }

    private String buildBookingKey(QueueEntry entry) {
        return entry.getQueueKey() + ":" + entry.getId();
    }
}


