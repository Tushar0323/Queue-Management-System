package com.tushar.queuemanagementsystem.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "queue_control", uniqueConstraints = {
        @UniqueConstraint(name = "uk_queue_control_key", columnNames = "queue_key")
})
public class QueueControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "queue_key", nullable = false, length = 120)
    private String queueKey;

    @Column(nullable = false)
    private boolean paused = false;

    public Long getId() { return id; }
    public String getQueueKey() { return queueKey; }
    public void setQueueKey(String queueKey) { this.queueKey = queueKey; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }
}
