package com.onclass.capability.domain.port;

import com.onclass.capability.domain.model.Capability;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CapabilityRepositoryPort {

    Mono<Capability> save(Capability capability);

    // Consulta si ya existe una capacidad con el nombre normalizado.
    Mono<Boolean> existsByNormalizedName(String normalizedName);

    // Retorna todas las capacidades registradas.
    Flux<Capability> findAll();

}
