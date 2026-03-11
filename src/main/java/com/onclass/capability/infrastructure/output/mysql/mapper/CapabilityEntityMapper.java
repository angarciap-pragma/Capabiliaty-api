package com.onclass.capability.infrastructure.output.mysql.mapper;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.infrastructure.output.mysql.entity.CapabilityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring") // Registra la implementacion generada como bean de Spring.
public interface CapabilityEntityMapper {

    @Mapping(target = "name", expression = "java(capability.getName())") // Copia el nombre tal como vive en el dominio.
    @Mapping(target = "description", expression = "java(capability.getDescription())") // Copia la descripcion tal como vive en el dominio.
    @Mapping(target = "normalizedName", expression = "java(normalizeName(capability.getName()))") // Genera el nombre normalizado para persistencia.
    @Mapping(target = "technologyIds", expression = "java(serializeTechnologyIds(capability.getTechnologyIds()))") // Serializa la lista de tecnologias a texto.
    CapabilityEntity toEntity(Capability capability); // Convierte el agregado del dominio a entidad persistente.

    default Capability toDomain(CapabilityEntity entity) { // Convierte una entidad persistida al agregado del dominio.
        return Capability.rehydrate( // Reconstruye el agregado aplicando validaciones del dominio.
                entity.getId(), // Toma el id persistido.
                entity.getName(), // Toma el nombre persistido.
                entity.getDescription(), // Toma la descripcion persistida.
                deserializeTechnologyIds(entity.getTechnologyIds()) // Convierte la cadena de ids a lista de Long.
        );
    }

    default String normalizeName(String name) { // Normaliza el nombre para comparaciones y unicidad.
        return name.trim() // Elimina espacios laterales.
                .replaceAll("\\s+", " ") // Colapsa multiples espacios internos.
                .toLowerCase(Locale.ROOT); // Convierte a minusculas con una configuracion regional estable.
    }

    default String serializeTechnologyIds(List<Long> technologyIds) { // Convierte la lista de ids a una cadena separada por comas.
        return technologyIds.stream() // Recorre cada id de tecnologia.
                .map(String::valueOf) // Convierte cada id a texto.
                .collect(Collectors.joining(",")); // Une todos los ids en una sola cadena.
    }

    default List<Long> deserializeTechnologyIds(String serializedTechnologyIds) { // Convierte la cadena persistida a lista de ids.
        if (serializedTechnologyIds == null || serializedTechnologyIds.isBlank()) { // Verifica si no hay contenido serializado.
            return List.of(); // Devuelve una lista vacia si no hay ids almacenados.
        }
        return Arrays.stream(serializedTechnologyIds.split(",")) // Divide la cadena por comas.
                .map(String::trim) // Limpia espacios alrededor de cada token.
                .filter(token -> !token.isEmpty()) // Descarta tokens vacios.
                .map(Long::parseLong) // Convierte cada token a Long.
                .toList(); // Devuelve la lista final de ids.
    }
}
