package com.tushar.queuemanagementsystem.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tushar.queuemanagementsystem.domain.entity.AdminAssignment;

public interface AdminAssignmentRepository extends JpaRepository<AdminAssignment, Long> {
}
