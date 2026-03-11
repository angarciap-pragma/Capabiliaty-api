package com.onclass.capability.domain.model;

import com.onclass.capability.domain.exception.ValidationException;
import lombok.Getter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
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

    public static Capability create(String name, String description, List<Long> technologyIds) { // Fabrica una nueva capacidad para creacion.
        return new Capability(null, name, description, technologyIds); // Usa id nulo porque aun no ha sido persistida.
    }

    public static Capability rehydrate(Long id, String name, String description, List<Long> technologyIds) { // Reconstruye una capacidad desde persistencia.
        if (id == null) { // Valida que una entidad existente siempre tenga id.
            throw new ValidationException("Capability id is required"); // Falla si el registro recuperado no tiene identificador.
        }
        return new Capability(id, name, description, technologyIds); // Reutiliza las mismas invariantes del agregado.
    }

    private static String validateName(String name) { // Valida el nombre de la capacidad.
        if (name == null || name.trim().isEmpty()) { // Verifica que el nombre exista y no sea solo espacios.
            throw new ValidationException("name is required"); // Falla si el nombre es obligatorio y no se proporciono.
        }

        String value = name.trim(); // Elimina espacios laterales antes de validar longitud.
        if (value.length() > NAME_MAX_LENGTH) { // Verifica la longitud maxima permitida.
            throw new ValidationException("name exceeds 50 characters"); // Falla si el nombre es demasiado largo.
        }

        return value; // Devuelve el nombre limpio y validado.
    }

    private static String validateDescription(String description) { // Valida la descripcion de la capacidad.
        if (description == null || description.trim().isEmpty()) { // Verifica que exista una descripcion no vacia.
            throw new ValidationException("description is required"); // Falla si la descripcion es obligatoria y no se proporciono.
        }

        String value = description.trim(); // Elimina espacios laterales antes de validar longitud.
        if (value.length() > DESCRIPTION_MAX_LENGTH) { // Verifica la longitud maxima permitida.
            throw new ValidationException("description exceeds 90 characters"); // Falla si la descripcion es demasiado larga.
        }

        return value; // Devuelve la descripcion limpia y validada.
    }

    private static List<Long> validateTechnologyIds(List<Long> technologyIds) { // Valida la lista de tecnologias asociadas.
        if (technologyIds == null) { // Verifica que la lista exista.
            throw new ValidationException("technologies are required"); // Falla si no se proporciono la coleccion.
        }

        List<Long> trimmed = new ArrayList<>(technologyIds); // Copia la lista recibida para trabajar sobre una coleccion propia.
        if (trimmed.size() < MIN_TECHNOLOGIES) { // Verifica el minimo de tecnologias.
            throw new ValidationException("Capability must have at least 3 technologies"); // Falla si hay menos del minimo permitido.
        }
        if (trimmed.size() > MAX_TECHNOLOGIES) { // Verifica el maximo de tecnologias.
            throw new ValidationException("Capability supports at most 20 technologies"); // Falla si se excede el maximo permitido.
        }
        if (trimmed.stream().anyMatch(id -> id == null || id <= 0)) { // Verifica que todos los ids sean positivos y no nulos.
            throw new ValidationException("Capability technologies contain invalid ids"); // Falla si algun id es invalido.
        }

        Set<Long> unique = new LinkedHashSet<>(trimmed); // Elimina repetidos manteniendo el orden original.
        if (unique.size() != trimmed.size()) { // Compara tamaños para detectar duplicados.
            throw new ValidationException("Capability technologies cannot be repeated"); // Falla si hay ids repetidos.
        }

        return List.copyOf(trimmed); // Devuelve una copia inmutable para proteger el agregado.
    }

    public String normalizedName() { // Expone una version normalizada del nombre para comparaciones.
        return name.trim() // Elimina espacios laterales.
                .toLowerCase(Locale.ROOT); // Convierte el texto a minusculas de forma consistente.
    }
}
