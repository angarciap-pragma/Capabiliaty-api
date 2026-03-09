package com.onclass.capability.domain.model;

import java.util.List;

public record CapabilityPage(
        List<CapabilityListItem> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        String sortBy,
        String direction
) {
}
