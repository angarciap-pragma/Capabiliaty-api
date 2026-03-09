package com.onclass.capability.infrastructure.output.mysql.repository;

import com.onclass.capability.infrastructure.output.mysql.entity.CapabilityEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface CapabilityReactiveRepository extends ReactiveCrudRepository<CapabilityEntity, Long> {

    Mono<Boolean> existsByNormalizedName(String normalizedName);
}

