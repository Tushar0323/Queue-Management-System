package com.tushar.queuemanagementsystem.repository;

import com.tushar.queuemanagementsystem.model.QueueControl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QueueControlRepository extends JpaRepository<QueueControl, Long> {
    Optional<QueueControl> findByQueueKey(String queueKey);
}


