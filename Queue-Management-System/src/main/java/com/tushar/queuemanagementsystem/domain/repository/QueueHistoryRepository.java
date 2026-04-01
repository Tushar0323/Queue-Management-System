package com.tushar.queuemanagementsystem.domain.repository;

import com.tushar.queuemanagementsystem.domain.entity.QueueHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueueHistoryRepository extends JpaRepository<QueueHistory, Long> {
}
