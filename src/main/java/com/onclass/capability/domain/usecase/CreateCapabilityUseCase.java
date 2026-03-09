package com.onclass.capability.domain.usecase;

import com.onclass.capability.domain.model.Capability;
import reactor.core.publisher.Mono;

public interface CreateCapabilityUseCase {

    Mono<Capability> createCapability(Capability capability);
}

