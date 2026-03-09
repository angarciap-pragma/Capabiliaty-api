package com.onclass.capability.infrastructure.output.mysql.mapper;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.infrastructure.output.mysql.entity.CapabilityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// Convierte entre el modelo de dominio y la entidad de infraestructura.
@Mapper(componentModel = "spring")
public interface CapabilityEntityMapper {

    @Mapping(target = "normalizedName", expression = "java(normalizeName(capability.getName()))")
    @Mapping(target = "technologyIds", expression = "java(serializeTechnologyIds(capability.getTechnologyIds()))")
    CapabilityEntity toEntity(Capability capability);

    default Capability toDomain(CapabilityEntity entity) {
        return Capability.rehydrate(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                deserializeTechnologyIds(entity.getTechnologyIds())
        );
    }

    // Normaliza el nombre para validaciones de unicidad.
    default String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    default String serializeTechnologyIds(List<Long> technologyIds) {
        return technologyIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    default List<Long> deserializeTechnologyIds(String serializedTechnologyIds) {
        if (serializedTechnologyIds == null || serializedTechnologyIds.isBlank()) {
            return List.of();
        }
        return Arrays.stream(serializedTechnologyIds.split(","))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .map(Long::parseLong)
                .toList();
    }
}
