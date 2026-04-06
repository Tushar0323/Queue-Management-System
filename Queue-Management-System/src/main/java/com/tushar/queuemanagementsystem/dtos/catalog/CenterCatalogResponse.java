package com.tushar.queuemanagementsystem.dtos.catalog;

import com.tushar.queuemanagementsystem.model.enums.CenterType;

public record CenterCatalogResponse(
        Long id,
        String name,
        CenterType type,
        String address,
        boolean active
) {
}


