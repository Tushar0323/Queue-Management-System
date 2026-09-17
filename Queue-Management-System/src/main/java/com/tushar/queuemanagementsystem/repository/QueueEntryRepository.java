package com.tushar.queuemanagementsystem.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tushar.queuemanagementsystem.model.QueueEntry;
import com.tushar.queuemanagementsystem.model.enums.QueueStatus;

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

    @Query("SELECT e FROM QueueEntry e "
            + "LEFT JOIN FETCH e.user "
            + "LEFT JOIN FETCH e.center "
            + "LEFT JOIN FETCH e.service "
            + "WHERE e.user.id = :userId AND e.queueDate >= :queueDate "
            + "ORDER BY e.enqueuedAt DESC")
    List<QueueEntry> findByUserIdAndQueueDateGreaterThanEqualWithJoin(
            @Param("userId") Long userId,
            @Param("queueDate") LocalDate queueDate,
            Pageable pageable
    );

    @Query("SELECT e FROM QueueEntry e "
            + "LEFT JOIN FETCH e.center "
            + "LEFT JOIN FETCH e.service "
            + "WHERE e.id IN :ids")
    List<QueueEntry> findByIdsWithJoin(@Param("ids") Collection<Long> ids);

    @Query("SELECT MAX(e.id) FROM QueueEntry e "
            + "WHERE e.queueKey = :queueKey AND e.queueDate = :queueDate")
    Optional<Long> findMaxIdByQueueKeyAndDate(
            @Param("queueKey") String queueKey,
            @Param("queueDate") LocalDate queueDate
    );
}
