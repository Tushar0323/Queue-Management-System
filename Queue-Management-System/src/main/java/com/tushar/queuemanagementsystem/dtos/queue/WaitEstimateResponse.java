package com.tushar.queuemanagementsystem.dtos.queue;

public record WaitEstimateResponse(
        String queueKey,
        int currentQueueLength,
        double averageServiceMinutes,
        int activeCounters,
        int estimatedWaitMinutes
) {
}


