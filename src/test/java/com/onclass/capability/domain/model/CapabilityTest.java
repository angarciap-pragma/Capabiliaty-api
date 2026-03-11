package com.onclass.capability.domain.model;

import com.onclass.capability.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals; // Importa la asercion de igualdad.
import static org.junit.jupiter.api.Assertions.assertThrows; // Importa la asercion para excepciones.


class CapabilityTest {

    @Test
    void createShouldKeepOriginalValues() { // Valida que la fabrica preserve los valores originales validos.
        Capability capability = Capability.create( // Construye una capacidad valida usando la fabrica del dominio.
                "  Backend  ",
                "  Backend role  ",
                List.of(1L, 2L, 3L)
        );

        assertEquals("Backend", capability.getName()); // Verifica que el dominio recorte los espacios laterales del nombre.
        assertEquals("Backend role", capability.getDescription()); // Verifica que el dominio recorte los espacios laterales de la descripcion.
        assertEquals(List.of(1L, 2L, 3L), capability.getTechnologyIds()); // Verifica que se conserven los ids de tecnologias.
        assertEquals(null, capability.getId()); // Verifica que el id sea nulo al crear una nueva capacidad.
    }

    @Test
    void normalizedNameShouldCollapseSpacesAndLowercase() { // Valida la normalizacion del nombre para comparaciones.
        Capability capability = Capability.create( // Construye una capacidad con espacios irregulares en el nombre.
                "  Back   End  ",
                "Valid description",
                List.of(1L, 2L, 3L)
        );

        assertEquals("back   end", capability.normalizedName()); // Verifica que el nombre normalizado conserve espacios internos y convierta a minusculas.
    }

    @Test
    void createShouldFailWhenNameIsBlank() { // Valida que no se permita un nombre vacio.
        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("   ", "Valid description", List.of(1L, 2L, 3L))
        );

        assertEquals("name is required", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenDescriptionIsBlank() { // Valida que no se permita una descripcion vacia.
        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("Backend", "   ", List.of(1L, 2L, 3L))
        );

        assertEquals("description is required", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenNameLengthExceedsLimit() { // Valida que el nombre no supere el maximo permitido.
        String invalidName = "A".repeat(51); // Construye un nombre con 51 caracteres.

        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create(invalidName, "Valid description", List.of(1L, 2L, 3L))
        );

        assertEquals("name exceeds 50 characters", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenDescriptionLengthExceedsLimit() { // Valida que la descripcion no supere el maximo permitido.
        String invalidDescription = "D".repeat(91); // Construye una descripcion con 91 caracteres.

        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("Backend", invalidDescription, List.of(1L, 2L, 3L))
        );

        assertEquals("description exceeds 90 characters", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenTechnologiesAreLessThanThree() { // Valida que la capacidad tenga al menos tres tecnologias.
        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", List.of(1L, 2L))
        );

        assertEquals("Capability must have at least 3 technologies", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenTechnologiesAreMoreThanTwenty() { // Valida que no se permitan mas de veinte tecnologias.
        List<Long> technologyIds = java.util.stream.LongStream.rangeClosed(1, 21).boxed().toList(); // Construye una lista con 21 ids.

        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", technologyIds)
        );

        assertEquals("Capability supports at most 20 technologies", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void createShouldFailWhenTechnologiesContainDuplicates() { // Valida que no se permitan tecnologias repetidas.
        ValidationException exception = assertThrows( // Ejecuta la fabrica esperando una excepcion de validacion.
                ValidationException.class,
                () -> Capability.create("Backend", "Backend role", List.of(1L, 2L, 2L))
        );

        assertEquals("Capability technologies cannot be repeated", exception.getMessage()); // Verifica el mensaje exacto del error.
    }
}
