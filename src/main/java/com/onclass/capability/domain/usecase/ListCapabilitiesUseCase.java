package com.onclass.capability.domain.usecase;

import com.onclass.capability.domain.model.CapabilityPage;
import reactor.core.publisher.Mono;

public interface ListCapabilitiesUseCase {

    Mono<CapabilityPage> listCapabilities(int page, int size, String sortBy, String direction);
}
