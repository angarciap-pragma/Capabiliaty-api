package com.onclass.capability.application.service;

import com.onclass.capability.domain.exception.ConflictException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono; // Permite construir el flujo reactivo de respuesta.

/**
 * Implementa el caso de uso encargado de registrar capacidades.
 */
@Slf4j
@RequiredArgsConstructor
public class CreateCapabilityService implements CreateCapabilityUseCase {

    private final CapabilityRepositoryPort capabilityRepositoryPort;

    @Override
    public Mono<Capability> createCapability(Capability capability) {
        return Mono.justOrEmpty(capability)
                .switchIfEmpty(Mono.error(new ValidationException("Capability payload is required")))// valida que el payload exista
                .filter(c -> c.getId() == null)// valida que id sea null en creación
                .switchIfEmpty(Mono.error(new ValidationException("Capability id must be null for creation")))// consulta unicidad
                .flatMap(c ->
                        capabilityRepositoryPort.existsByNormalizedName(c.normalizedName())
                                .filter(Boolean.TRUE::equals)// si existe lanza error
                                .doOnNext(e -> log.warn("Duplicated capability name '{}'", c.getName()))
                                .flatMap(e -> Mono.<Capability>error(new ConflictException("Capability name already exists")))
                                .switchIfEmpty(
                                        Mono.defer(() -> capabilityRepositoryPort.save(c)
                                                .doOnSuccess(saved ->
                                                        log.info("Capability persisted with id={}", saved.getId())))
                                )
                );
    }
}
