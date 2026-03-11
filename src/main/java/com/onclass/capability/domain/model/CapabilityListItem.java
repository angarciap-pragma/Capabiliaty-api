package com.onclass.capability.domain.model;

import java.util.List;

public record CapabilityListItem( // Representa un item de la respuesta paginada.
        Long id,
        String name,
        String description,
        List<TechnologySummary> technologies
) {
}
