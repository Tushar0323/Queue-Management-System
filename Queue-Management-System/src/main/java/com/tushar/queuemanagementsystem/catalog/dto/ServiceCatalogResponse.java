package com.tushar.queuemanagementsystem.catalog.dto;

public record ServiceCatalogResponse(
        Long id,
        Long centerId,
        String name,
        String code,
        Integer averageServiceMinutes,
        Integer counters,
        boolean active
) {
}
