package com.onclass.capability.application.service;

import com.onclass.capability.domain.exception.NotFoundException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyCommandPort;
import com.onclass.capability.domain.usecase.DeleteCapabilityUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementa la HU 6 para eliminar capacidades y tecnologias huerfanas.
 */
@Slf4j
@RequiredArgsConstructor
public class DeleteCapabilityService implements DeleteCapabilityUseCase {

    private final CapabilityRepositoryPort capabilityRepositoryPort;
    private final TechnologyCommandPort technologyCommandPort;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<Void> deleteById(Long id) {
        if (id == null || id <= 0) {
            return Mono.error(new ValidationException("Capability id must be greater than 0"));
        }

        return capabilityRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Capability not found")))
                .flatMap(targetCapability -> capabilityRepositoryPort.findAll()
                        .filter(existing -> !existing.getId().equals(id))
                        .collectList()
                        .flatMap(otherCapabilities -> deleteCapabilityAndOrphanTechnologies(
                                id,
                                targetCapability,
                                otherCapabilities
                        )));
    }

    private Mono<Void> deleteCapabilityAndOrphanTechnologies(
            Long capabilityId,
            Capability targetCapability,
            List<Capability> otherCapabilities
    ) {
        Set<Long> stillReferencedTechnologyIds = otherCapabilities.stream()
                .flatMap(capability -> capability.getTechnologyIds().stream())
                .collect(Collectors.toSet());

        List<Long> orphanTechnologyIds = targetCapability.getTechnologyIds().stream()
                .filter(technologyId -> !stillReferencedTechnologyIds.contains(technologyId))
                .toList();

        log.debug(
                "Deleting capability id={} with orphan technologyIds={}",
                capabilityId,
                orphanTechnologyIds
        );

        return capabilityRepositoryPort.deleteById(capabilityId)
                .then(technologyCommandPort.deleteByIds(orphanTechnologyIds))
                .as(transactionalOperator::transactional)
                .doOnSuccess(unused -> log.info("Capability deleted id={}", capabilityId));
    }
}
