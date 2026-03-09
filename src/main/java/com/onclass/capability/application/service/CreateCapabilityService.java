package com.onclass.capability.application.service;

import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.exception.ConflictException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.Locale;

@RequiredArgsConstructor
public class CreateCapabilityService implements CreateCapabilityUseCase {

    private final CapabilityRepositoryPort capabilityRepositoryPort;

    // Ejecuta el registro de capacidad aplicando validaciones y unicidad.
    @Override
    public Mono<Capability> createCapability(Capability capability) {
        // Envuelve la logica para que errores de validacion sean reactivos.
        return Mono.defer(() -> {
            if (capability == null) {
                throw new ValidationException("Capability payload is required");
            }
            // Calcula nombre normalizado para validar unicidad sin mayusculas.
            String normalizedName = normalizeName(capability.getName());
            // Verifica que en creacion no se reciba id.
            if (capability.getId() != null) {
                throw new ValidationException("Capability id must be null for creation");
            }

            // Valida que no exista el nombre y persiste si esta disponible.
            return capabilityRepositoryPort.existsByNormalizedName(normalizedName)
                    // Evalua el resultado de existencia para decidir flujo.
                    .flatMap(exists -> {
                        // Si ya existe, retorna error de nombre duplicado.
                        if (exists) {
                            return Mono.error(new ConflictException("Capability name already exists"));
                        }
            // Si no existe, guarda la nueva capacidad.
                        return capabilityRepositoryPort.save(capability);
                    });
        });
    }

    // Normaliza el nombre para aplicar unicidad sin depender de formato.
    private String normalizeName(String name) {
        // Convierte el nombre a minusculas usando locale estable.
        return name.toLowerCase(Locale.ROOT);
    }
}
