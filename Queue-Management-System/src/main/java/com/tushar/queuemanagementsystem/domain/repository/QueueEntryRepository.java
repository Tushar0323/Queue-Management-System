package com.tushar.queuemanagementsystem.domain.repository;

import com.tushar.queuemanagementsystem.domain.entity.QueueEntry;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QueueEntryRepository extends JpaRepository<QueueEntry, Long> {

    long countByQueueKeyAndQueueDateAndStatusIn(String queueKey, LocalDate date, Collection<QueueStatus> statuses);

    List<QueueEntry> findByQueueKeyAndQueueDateAndStatusInOrderByEnqueuedAtAsc(
            String queueKey,
            LocalDate date,
            Collection<QueueStatus> statuses
    );

    Optional<QueueEntry> findFirstByQueueKeyAndQueueDateAndStatusOrderByEnqueuedAtAsc(
            String queueKey,
            LocalDate date,
            QueueStatus status
    );

    int countByQueueKeyAndQueueDate(String queueKey, LocalDate queueDate);

    List<QueueEntry> findByCenterIdAndQueueDateOrderByEnqueuedAtAsc(Long centerId, LocalDate queueDate);

        List<QueueEntry> findByUserIdAndQueueDateGreaterThanEqualOrderByEnqueuedAtDesc(Long userId, LocalDate queueDate, Pageable pageable);
}
