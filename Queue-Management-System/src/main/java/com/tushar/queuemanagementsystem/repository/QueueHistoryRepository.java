package com.tushar.queuemanagementsystem.repository;

import com.tushar.queuemanagementsystem.model.QueueHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueueHistoryRepository extends JpaRepository<QueueHistory, Long> {
}


