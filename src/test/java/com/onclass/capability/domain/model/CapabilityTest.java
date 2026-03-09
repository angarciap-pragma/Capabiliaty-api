package com.onclass.capability.domain.model;

import com.onclass.capability.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Prueba invariantes del modelo de dominio Capability.
class CapabilityTest {

    @Test
    void createShouldTrimValues() {
        Capability capability = Capability.create(
                "  Backend  ",
                "  Backend role  ",
                List.of(1L, 2L, 3L)
        );

        assertEquals("Backend", capability.getName());
        assertEquals("Backend role", capability.getDescription());
        assertEquals(List.of(1L, 2L, 3L), capability.getTechnologyIds());
        assertEquals(null, capability.getId());
    }

    @Test
    void createShouldFailWhenNameIsBlank() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("   ", "Valid description", List.of(1L, 2L, 3L))
        );

        assertEquals("Capability name is required", exception.getMessage());
    }

    @Test
    void createShouldFailWhenDescriptionIsBlank() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("Backend", "   ", List.of(1L, 2L, 3L))
        );

        assertEquals("Capability description is required", exception.getMessage());
    }

    @Test
    void createShouldFailWhenNameLengthExceedsLimit() {
        String invalidName = "A".repeat(51);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create(invalidName, "Valid description", List.of(1L, 2L, 3L))
        );

        assertEquals("Capability name exceeds 50 characters", exception.getMessage());
    }

    @Test
    void createShouldFailWhenDescriptionLengthExceedsLimit() {
        String invalidDescription = "D".repeat(91);

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("Backend", invalidDescription, List.of(1L, 2L, 3L))
        );

        assertEquals("Capability description exceeds 90 characters", exception.getMessage());
    }

    @Test
    void createShouldFailWhenTechnologiesAreLessThanThree() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", List.of(1L, 2L))
        );

        assertEquals("Capability must have at least 3 technologies", exception.getMessage());
    }

    @Test
    void createShouldFailWhenTechnologiesAreMoreThanTwenty() {
        List<Long> technologyIds = java.util.stream.LongStream.rangeClosed(1, 21).boxed().toList();

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", technologyIds)
        );

        assertEquals("Capability supports at most 20 technologies", exception.getMessage());
    }

    @Test
    void createShouldFailWhenTechnologiesContainDuplicates() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", List.of(1L, 2L, 2L))
        );

        assertEquals("Capability technologies cannot be repeated", exception.getMessage());
    }
}
