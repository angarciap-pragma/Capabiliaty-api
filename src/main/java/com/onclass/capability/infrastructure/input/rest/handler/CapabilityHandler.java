package com.onclass.capability.infrastructure.input.rest.handler;

import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.infrastructure.input.rest.dto.request.CreateCapabilityRequest;
import com.onclass.capability.infrastructure.input.rest.mapper.CapabilityRestMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityHandler {

    private final CreateCapabilityUseCase createCapabilityUseCase;
    private final CapabilityRestMapper capabilityRestMapper;
    private final Validator validator;

    // Registra una nueva capacidad aplicando validaciones de entrada y dominio.
    public Mono<ServerResponse> createCapability(ServerRequest request) {
        return request.bodyToMono(CreateCapabilityRequest.class)
                .switchIfEmpty(Mono.error(new ValidationException("Capability payload is required")))
                .flatMap(this::validateRequest)
                .doOnNext(validRequest -> log.info("Creating capability with name='{}'", validRequest.name()))
                .map(capabilityRestMapper::toDomain)
                .flatMap(createCapabilityUseCase::createCapability)
                .map(capabilityRestMapper::toResponse)
                .doOnNext(response -> log.info("Capability created successfully with id={}", response.id()))
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    // Ejecuta validaciones de bean validation sobre el request.
    private Mono<CreateCapabilityRequest> validateRequest(CreateCapabilityRequest request) {
        Set<ConstraintViolation<CreateCapabilityRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return Mono.just(request);
        }
        String message = violations.iterator().next().getMessage();
        return Mono.error(new ValidationException(message));
    }
}
