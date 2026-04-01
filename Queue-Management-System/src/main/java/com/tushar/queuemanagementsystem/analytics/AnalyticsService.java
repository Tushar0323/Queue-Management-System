package com.tushar.queuemanagementsystem.analytics;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.tushar.queuemanagementsystem.domain.entity.QueueEntry;
import com.tushar.queuemanagementsystem.domain.entity.ServiceDefinition;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;
import com.tushar.queuemanagementsystem.domain.repository.QueueEntryRepository;
import com.tushar.queuemanagementsystem.queue.RedisQueueStore;
import com.tushar.queuemanagementsystem.queue.dto.WaitEstimateResponse;

@Service
public class AnalyticsService {

    private final QueueEntryRepository queueEntryRepository;
    private final RedisQueueStore redisQueueStore;
    private final StringRedisTemplate redisTemplate;

    public AnalyticsService(QueueEntryRepository queueEntryRepository,
                            RedisQueueStore redisQueueStore,
                            StringRedisTemplate redisTemplate) {
        this.queueEntryRepository = queueEntryRepository;
        this.redisQueueStore = redisQueueStore;
        this.redisTemplate = redisTemplate;
    }

    public int estimateWaitMinutes(String queueKey, ServiceDefinition service, int position) {
        double avgServiceMinutes = estimateAverageServiceMinutes(queueKey, service);
        int effectiveCounters = Math.max(service.getCounters(), 1);
        return (int) Math.ceil((Math.max(position - 1, 0) * avgServiceMinutes) / effectiveCounters);
    }

    public WaitEstimateResponse queueEstimate(String queueKey, ServiceDefinition service) {
        long length = redisQueueStore.size(queueKey);
        double avgServiceMinutes = estimateAverageServiceMinutes(queueKey, service);
        int counters = Math.max(service.getCounters(), 1);
        int estimate = (int) Math.ceil((length * avgServiceMinutes) / counters);

        return new WaitEstimateResponse(queueKey, (int) length, avgServiceMinutes, counters, estimate);
    }

    public void recordServiceCompletion(Long serviceId, double completionMinutes) {
        String avgKey = avgKey(serviceId);
        String currentRaw = redisTemplate.opsForValue().get(avgKey);
        double current = currentRaw == null ? completionMinutes : Double.parseDouble(currentRaw);
        double updated = (current * 0.7) + (completionMinutes * 0.3);
        redisTemplate.opsForValue().set(avgKey, String.format("%.2f", updated), 1, TimeUnit.DAYS);
    }

    private double estimateAverageServiceMinutes(String queueKey, ServiceDefinition service) {
        String cached = redisTemplate.opsForValue().get(avgKey(service.getId()));
        if (cached != null) {
            return Math.max(Double.parseDouble(cached), 1);
        }

        List<QueueEntry> completed = queueEntryRepository
                .findByQueueKeyAndQueueDateAndStatusInOrderByEnqueuedAtAsc(
                        queueKey,
                        LocalDate.now(),
                        List.of(QueueStatus.COMPLETED)
                );

        if (completed.size() < 3) {
            return Math.max(service.getAverageServiceMinutes(), 1);
        }

        double avgSeconds = completed.stream()
                .filter(entry -> entry.getCalledAt() != null && entry.getCompletedAt() != null)
                .mapToLong(entry -> Duration.between(entry.getCalledAt(), entry.getCompletedAt()).getSeconds())
                .filter(seconds -> seconds > 0)
                .average()
                .orElse(service.getAverageServiceMinutes() * 60.0);

        double minutes = Math.max(avgSeconds / 60.0, 1);
        redisTemplate.opsForValue().set(avgKey(service.getId()), String.format("%.2f", minutes), 1, TimeUnit.DAYS);
        return minutes;
    }

    private String avgKey(Long serviceId) {
        return "qms:service:avg:" + serviceId;
    }
}
