package com.tushar.queuemanagementsystem.queue.dto;

public record WaitEstimateResponse(
        String queueKey,
        int currentQueueLength,
        double averageServiceMinutes,
        int activeCounters,
        int estimatedWaitMinutes
) {
}
