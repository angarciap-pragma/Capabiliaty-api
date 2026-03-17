package com.onclass.capability.infrastructure.input.rest.mapper;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.infrastructure.input.rest.dto.request.CreateCapabilityRequest;
import com.onclass.capability.infrastructure.input.rest.dto.response.CapabilityResponse;
import org.mapstruct.Mapper;

/**
 * Convierte entre DTOs HTTP y el modelo de dominio del microservicio.
 */
@Mapper(componentModel = "spring") // Registra la implementacion generada como bean de Spring.
public interface CapabilityRestMapper {

    default Capability toDomain(CreateCapabilityRequest request) { // Construye el agregado de dominio desde el request.
        return Capability.create(request.name(), request.description(), request.technologyIds()); // Reutiliza la fabrica del dominio para aplicar invariantes.
    }

    CapabilityResponse toResponse(Capability capability); // Convierte el agregado de dominio al DTO de salida.
}
