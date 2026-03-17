package com.onclass.capability.domain.model;

import java.util.List;

/**
 * Representa un item del listado paginado de capacidades enriquecido con tecnologias.
 */
public record CapabilityListItem( // Representa un item de la respuesta paginada.
        Long id,
        String name,
        String description,
        List<TechnologySummary> technologies
) {
}
