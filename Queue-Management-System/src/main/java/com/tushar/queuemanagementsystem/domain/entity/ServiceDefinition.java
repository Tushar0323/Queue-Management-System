package com.tushar.queuemanagementsystem.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "service_definitions", indexes = {
        @Index(name = "idx_service_center", columnList = "center_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_service_center_code", columnNames = {"center_id", "code"})
})
public class ServiceDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "center_id", nullable = false)
    private ServiceCenter center;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false)
    private Integer averageServiceMinutes = 10;

    @Column(nullable = false)
    private Integer counters = 1;

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public ServiceCenter getCenter() { return center; }
    public void setCenter(ServiceCenter center) { this.center = center; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Integer getAverageServiceMinutes() { return averageServiceMinutes; }
    public void setAverageServiceMinutes(Integer averageServiceMinutes) { this.averageServiceMinutes = averageServiceMinutes; }
    public Integer getCounters() { return counters; }
    public void setCounters(Integer counters) { this.counters = counters; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
