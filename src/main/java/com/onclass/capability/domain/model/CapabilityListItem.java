package com.onclass.capability.domain.model;

import java.util.List;

public record CapabilityListItem(
        Long id,
        String name,
        String description,
        List<TechnologySummary> technologies
) {
}
