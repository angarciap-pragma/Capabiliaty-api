package com.onclass.capability.infrastructure.output.mysql.repository;

import com.onclass.capability.infrastructure.output.mysql.entity.CapabilityEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository; // Expone operaciones CRUD reactivas.
import reactor.core.publisher.Mono; // Permite retornar cero o un resultado de forma reactiva.

public interface CapabilityReactiveRepository extends ReactiveCrudRepository<CapabilityEntity, Long> { // Repositorio reactivo para capacidades.

    Mono<Boolean> existsByNormalizedName(String normalizedName); // Consulta si ya existe una fila con ese nombre normalizado.
}
