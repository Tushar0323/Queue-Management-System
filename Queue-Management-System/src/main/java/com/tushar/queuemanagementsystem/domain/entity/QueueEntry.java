package com.tushar.queuemanagementsystem.domain.entity;

import java.time.Instant;
import java.time.LocalDate;

import com.tushar.queuemanagementsystem.domain.enums.QueuePriority;
import com.tushar.queuemanagementsystem.domain.enums.QueueStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "queue_entries", indexes = {
        @Index(name = "idx_queue_key_status", columnList = "queue_key,status"),
        @Index(name = "idx_queue_user", columnList = "user_id"),
        @Index(name = "idx_queue_date", columnList = "queue_date")
})
public class QueueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String tokenNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "center_id", nullable = false)
    private ServiceCenter center;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceDefinition service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id")
    private Slot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QueueStatus status = QueueStatus.WAITING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QueuePriority priority = QueuePriority.NORMAL;

    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @Column(name = "queue_key", nullable = false, length = 120)
    private String queueKey;

    @Column(name = "estimated_wait_minutes")
    private Integer estimatedWaitMinutes;

    @Column(name = "near_notification_sent", nullable = false)
    private boolean nearNotificationSent = false;

    @Column(name = "called_by_counter", length = 40)
    private String calledByCounter;

    @Column(nullable = false, updatable = false)
    private Instant enqueuedAt;

    private Instant calledAt;

    private Instant completedAt;

    @PrePersist
    void prePersist() {
        enqueuedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(String tokenNumber) { this.tokenNumber = tokenNumber; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }
    public ServiceCenter getCenter() { return center; }
    public void setCenter(ServiceCenter center) { this.center = center; }
    public ServiceDefinition getService() { return service; }
    public void setService(ServiceDefinition service) { this.service = service; }
    public Slot getSlot() { return slot; }
    public void setSlot(Slot slot) { this.slot = slot; }
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) { this.status = status; }
    public QueuePriority getPriority() { return priority; }
    public void setPriority(QueuePriority priority) { this.priority = priority; }
    public LocalDate getQueueDate() { return queueDate; }
    public void setQueueDate(LocalDate queueDate) { this.queueDate = queueDate; }
    public String getQueueKey() { return queueKey; }
    public void setQueueKey(String queueKey) { this.queueKey = queueKey; }
    public Integer getEstimatedWaitMinutes() { return estimatedWaitMinutes; }
    public void setEstimatedWaitMinutes(Integer estimatedWaitMinutes) { this.estimatedWaitMinutes = estimatedWaitMinutes; }
    public boolean isNearNotificationSent() { return nearNotificationSent; }
    public void setNearNotificationSent(boolean nearNotificationSent) { this.nearNotificationSent = nearNotificationSent; }
    public String getCalledByCounter() { return calledByCounter; }
    public void setCalledByCounter(String calledByCounter) { this.calledByCounter = calledByCounter; }
    public Instant getEnqueuedAt() { return enqueuedAt; }
    public Instant getCalledAt() { return calledAt; }
    public void setCalledAt(Instant calledAt) { this.calledAt = calledAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
