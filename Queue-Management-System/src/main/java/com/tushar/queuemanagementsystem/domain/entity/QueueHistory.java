package com.tushar.queuemanagementsystem.domain.entity;

import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "queue_history", indexes = {
        @Index(name = "idx_history_entry", columnList = "queue_entry_id,changed_at")
})
public class QueueHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "queue_entry_id", nullable = false)
    private QueueEntry queueEntry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QueueStatus status;

    @Column(nullable = false, updatable = false, name = "changed_at")
    private Instant changedAt;

    @Column(length = 255)
    private String remarks;

    @PrePersist
    void prePersist() {
        changedAt = Instant.now();
    }

    public Long getId() { return id; }
    public QueueEntry getQueueEntry() { return queueEntry; }
    public void setQueueEntry(QueueEntry queueEntry) { this.queueEntry = queueEntry; }
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) { this.status = status; }
    public Instant getChangedAt() { return changedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
