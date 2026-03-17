package com.onclass.capability.domain.model;

import com.onclass.capability.domain.exception.ValidationException;

/**
 * Encapsula y valida los criterios de paginacion y ordenamiento del listado de capacidades.
 */
public record CapabilityListCriteria(
        int page,
        int size,
        String sortBy,
        String direction
) {

    private static final String SORT_BY_NAME = "name";
    private static final String SORT_BY_TECHNOLOGY_COUNT = "technologyCount";
    private static final String SORT_ASC = "asc";
    private static final String SORT_DESC = "desc";

    public CapabilityListCriteria {
        if (page < 0) {
            throw new ValidationException("Page must be greater than or equal to 0");
        }

        if (size <= 0) {
            throw new ValidationException("Size must be greater than 0");
        }

        sortBy = normalizeSortBy(sortBy);
        direction = normalizeDirection(direction);
    }

    private static String normalizeSortBy(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return SORT_BY_NAME;
        }

        String value = sortBy.trim();
        if (!SORT_BY_NAME.equals(value) && !SORT_BY_TECHNOLOGY_COUNT.equals(value)) {
            throw new ValidationException("SortBy must be 'name' or 'technologyCount'");
        }

        return value;
    }

    private static String normalizeDirection(String direction) {
        if (direction == null || direction.isBlank()) {
            return SORT_ASC;
        }

        String value = direction.trim().toLowerCase();
        if (!SORT_ASC.equals(value) && !SORT_DESC.equals(value)) {
            throw new ValidationException("Direction must be 'asc' or 'desc'");
        }

        return value;
    }
}
