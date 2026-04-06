package com.tushar.queuemanagementsystem.dtos.catalog;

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


