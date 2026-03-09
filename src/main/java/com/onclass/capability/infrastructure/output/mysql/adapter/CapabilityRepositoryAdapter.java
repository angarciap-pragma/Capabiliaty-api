package com.onclass.capability.infrastructure.output.mysql.adapter;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.infrastructure.output.mysql.mapper.CapabilityEntityMapper;
import com.onclass.capability.infrastructure.output.mysql.repository.CapabilityReactiveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Locale;

// Implementa el puerto de persistencia del dominio usando MySQL reactivo.
@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityRepositoryAdapter implements CapabilityRepositoryPort {

    private final CapabilityReactiveRepository capabilityReactiveRepository;
    private final CapabilityEntityMapper capabilityEntityMapper;

    // Consulta si existe una capacidad con ese nombre normalizado.
    @Override
    public Mono<Boolean> existsByNormalizedName(String normalizedName) {
        log.debug("Checking capability existence by normalizedName='{}'", normalizedName);
        // Ejecuta consulta reactiva asegurando formato normalizado.
        return capabilityReactiveRepository.existsByNormalizedName(normalizedName.toLowerCase(Locale.ROOT));
    }

    // Persiste una capacidad en la base de datos.
    @Override
    public Mono<Capability> save(Capability capability) {
        log.debug("Persisting capability with name='{}'", capability.getName());
        // Convierte el dominio a entidad para repositorio.
        return capabilityReactiveRepository.save(capabilityEntityMapper.toEntity(capability))
                // Convierte la entidad guardada de vuelta al dominio.
                .map(capabilityEntityMapper::toDomain)
                .doOnSuccess(saved -> log.info("Capability persisted with id={}", saved.getId()));
    }

    @Override
    public Flux<Capability> findAll() {
        return capabilityReactiveRepository.findAll()
                .map(capabilityEntityMapper::toDomain);
    }
}
