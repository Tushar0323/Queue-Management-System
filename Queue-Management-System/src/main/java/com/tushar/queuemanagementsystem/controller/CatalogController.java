package com.tushar.queuemanagementsystem.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tushar.queuemanagementsystem.dtos.catalog.CenterCatalogResponse;
import com.tushar.queuemanagementsystem.dtos.catalog.ServiceCatalogResponse;
import com.tushar.queuemanagementsystem.repository.ServiceCenterRepository;
import com.tushar.queuemanagementsystem.repository.ServiceDefinitionRepository;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {

    private final ServiceCenterRepository serviceCenterRepository;
    private final ServiceDefinitionRepository serviceDefinitionRepository;

    public CatalogController(ServiceCenterRepository serviceCenterRepository,
                             ServiceDefinitionRepository serviceDefinitionRepository) {
        this.serviceCenterRepository = serviceCenterRepository;
        this.serviceDefinitionRepository = serviceDefinitionRepository;
    }

    @GetMapping("/centers")
    public List<CenterCatalogResponse> centers() {
        // Note: Catalog endpoints are public for browsing, but booking requires authentication
        return serviceCenterRepository.findAll().stream()
                .map(center -> new CenterCatalogResponse(
                        center.getId(),
                        center.getName(),
                        center.getType(),
                        center.getAddress(),
                        center.isActive()
                ))
                .toList();
    }

    @GetMapping("/centers/{centerId}/services")
    public List<ServiceCatalogResponse> services(@PathVariable Long centerId) {
        return serviceDefinitionRepository.findByCenterIdAndActiveTrue(centerId).stream()
                .map(service -> new ServiceCatalogResponse(
                        service.getId(),
                        centerId,
                        service.getName(),
                        service.getCode(),
                        service.getAverageServiceMinutes(),
                        service.getCounters(),
                        service.isActive()
                ))
                .toList();
    }
}


