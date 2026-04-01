package com.tushar.queuemanagementsystem.catalog.dto;

import com.tushar.queuemanagementsystem.domain.enums.CenterType;

public record CenterCatalogResponse(
        Long id,
        String name,
        CenterType type,
        String address,
        boolean active
) {
}
