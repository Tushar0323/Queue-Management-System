package com.tushar.queuemanagementsystem.repository;

import com.tushar.queuemanagementsystem.model.ServiceCenter;
import com.tushar.queuemanagementsystem.model.enums.CenterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceCenterRepository extends JpaRepository<ServiceCenter, Long> {
	boolean existsByNameIgnoreCase(String name);
	Optional<ServiceCenter> findByNameIgnoreCase(String name);
	List<ServiceCenter> findByType(CenterType type);
}


