package com.tushar.queuemanagementsystem.domain.repository;

import com.tushar.queuemanagementsystem.domain.entity.ServiceDefinition;
import com.tushar.queuemanagementsystem.domain.enums.CenterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceDefinitionRepository extends JpaRepository<ServiceDefinition, Long> {
    List<ServiceDefinition> findByCenterIdAndActiveTrue(Long centerId);
    List<ServiceDefinition> findByCenter_TypeAndActiveTrue(CenterType type);
    boolean existsByCenterIdAndCodeIgnoreCase(Long centerId, String code);
}
