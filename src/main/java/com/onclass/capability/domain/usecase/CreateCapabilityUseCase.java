package com.onclass.capability.domain.usecase;

import com.onclass.capability.domain.model.Capability;
import reactor.core.publisher.Mono; // Permite devolver el resultado en forma reactiva.

/**
 * Declara el caso de uso para registrar capacidades.
 */
public interface CreateCapabilityUseCase {

    Mono<Capability> createCapability(Capability capability);
}
