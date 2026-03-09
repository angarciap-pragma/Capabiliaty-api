package com.onclass.capability.infrastructure.input.rest.mapper;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.infrastructure.input.rest.dto.request.CreateCapabilityRequest;
import com.onclass.capability.infrastructure.input.rest.dto.response.CapabilityResponse;
import org.mapstruct.Mapper;

// Convierte entre DTOs HTTP y el modelo de dominio.
@Mapper(componentModel = "spring")
public interface CapabilityRestMapper {

    // Construye el agregado aplicando invariantes del dominio.
    default Capability toDomain(CreateCapabilityRequest request) {
        return Capability.create(request.name(), request.description(), request.technologyIds());
    }

    CapabilityResponse toResponse(Capability capability);
}
