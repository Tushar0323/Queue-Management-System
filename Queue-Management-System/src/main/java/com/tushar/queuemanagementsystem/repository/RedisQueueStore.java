package com.tushar.queuemanagementsystem.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

@Component
public class RedisQueueStore {

    private static final double NORMAL_BASE = 1_000_000_000_000d;

    private final StringRedisTemplate redisTemplate;

    public RedisQueueStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void enqueue(String queueKey, long queueEntryId, boolean priority) {
        String id = String.valueOf(queueEntryId);
        long sequence = nextSequence(queueKey);
        double score = priority ? sequence : NORMAL_BASE + sequence;
        redisTemplate.opsForZSet().add(zsetKey(queueKey), id, score);
    }

    public Long dequeue(String queueKey) {
        ZSetOperations.TypedTuple<String> popped = redisTemplate.opsForZSet().popMin(zsetKey(queueKey));
        if (popped == null || popped.getValue() == null) {
            return null;
        }
        return Long.valueOf(popped.getValue());
    }

    public int getPosition(String queueKey, long queueEntryId) {
        Long rank = redisTemplate.opsForZSet().rank(zsetKey(queueKey), String.valueOf(queueEntryId));
        if (rank == null) {
            return -1;
        }
        return rank.intValue() + 1;
    }

    public long size(String queueKey) {
        Long size = redisTemplate.opsForZSet().size(zsetKey(queueKey));
        return size == null ? 0 : size;
    }

    public List<Long> readAllIds(String queueKey) {
        Set<String> values = redisTemplate.opsForZSet().range(zsetKey(queueKey), 0, -1);
        List<Long> result = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                result.add(Long.valueOf(value));
            }
        }
        return result;
    }

    public void rebuild(String queueKey, List<Long> ids) {
        redisTemplate.delete(zsetKey(queueKey));
        redisTemplate.delete(seqKey(queueKey));
        for (int i = 0; i < ids.size(); i++) {
            redisTemplate.opsForZSet().add(zsetKey(queueKey), String.valueOf(ids.get(i)), NORMAL_BASE + i + 1);
        }
        redisTemplate.opsForValue().set(seqKey(queueKey), String.valueOf(ids.size()));
    }

    private long nextSequence(String queueKey) {
        Long value = redisTemplate.opsForValue().increment(seqKey(queueKey));
        return value == null ? 1 : value;
    }

    private String zsetKey(String queueKey) {
        return "qms:queue:zset:" + queueKey;
    }

    private String seqKey(String queueKey) {
        return "qms:queue:seq:" + queueKey;
    }
}


