package com.onclass.capability.domain.model;

import java.util.List;

/**
 * Representa una pagina de resultados para el endpoint de listado de capacidades.
 */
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
