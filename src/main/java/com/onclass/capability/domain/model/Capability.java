package com.onclass.capability.domain.model;

import com.onclass.capability.domain.exception.ValidationException;
import lombok.Getter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Capability {

    private static final int NAME_MAX_LENGTH = 50;
    private static final int DESCRIPTION_MAX_LENGTH = 90;
    private static final int MIN_TECHNOLOGIES = 3;
    private static final int MAX_TECHNOLOGIES = 20;

    private final Long id;
    private final String name;
    private final String description;
    private final List<Long> technologyIds;

    private Capability(Long id, String name, String description, List<Long> technologyIds) {
        this.id = id;
        this.name = validateName(name);
        this.description = validateDescription(description);
        this.technologyIds = validateTechnologyIds(technologyIds);
    }

    // Factory para crear una nueva capacidad.
    public static Capability create(String name, String description, List<Long> technologyIds) {
        return new Capability(null, name, description, technologyIds);
    }

    // Factory para reconstruir desde base de datos.
    public static Capability rehydrate(Long id, String name, String description, List<Long> technologyIds) {
        if (id == null) {
            throw new ValidationException("Capability id is required");
        }
        return new Capability(id, name, description, technologyIds);
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Capability name is required");
        }

        String value = name.trim();

        if (value.length() > NAME_MAX_LENGTH) {
            throw new ValidationException("Capability name exceeds 50 characters");
        }

        return value;
    }

    private static String validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Capability description is required");
        }

        String value = description.trim();

        if (value.length() > DESCRIPTION_MAX_LENGTH) {
            throw new ValidationException("Capability description exceeds 90 characters");
        }

        return value;
    }

    private static List<Long> validateTechnologyIds(List<Long> technologyIds) {
        if (technologyIds == null) {
            throw new ValidationException("Capability technologies are required");
        }

        List<Long> trimmed = new ArrayList<>(technologyIds);
        if (trimmed.size() < MIN_TECHNOLOGIES) {
            throw new ValidationException("Capability must have at least 3 technologies");
        }
        if (trimmed.size() > MAX_TECHNOLOGIES) {
            throw new ValidationException("Capability supports at most 20 technologies");
        }
        if (trimmed.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ValidationException("Capability technologies contain invalid ids");
        }

        Set<Long> unique = new LinkedHashSet<>(trimmed);
        if (unique.size() != trimmed.size()) {
            throw new ValidationException("Capability technologies cannot be repeated");
        }

        return List.copyOf(trimmed);
    }
}
