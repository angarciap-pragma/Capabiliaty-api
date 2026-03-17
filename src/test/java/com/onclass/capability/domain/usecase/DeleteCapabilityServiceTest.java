package com.onclass.capability.domain.usecase;

import com.onclass.capability.application.service.DeleteCapabilityService;
import com.onclass.capability.domain.exception.NotFoundException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyCommandPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteCapabilityServiceTest {

    @Mock
    private CapabilityRepositoryPort capabilityRepositoryPort;

    @Mock
    private TechnologyCommandPort technologyCommandPort;

    @Mock
    private TransactionalOperator transactionalOperator;

    private DeleteCapabilityService deleteCapabilityService;

    @BeforeEach
    void setUp() {
        lenient().when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        deleteCapabilityService = new DeleteCapabilityService(
                capabilityRepositoryPort,
                technologyCommandPort,
                transactionalOperator
        );
    }

    @Test
    void deleteByIdShouldDeleteCapabilityAndOrphanTechnologies() {
        Capability target = Capability.rehydrate(1L, "Backend", "A", List.of(10L, 20L, 30L));
        Capability other = Capability.rehydrate(2L, "Frontend", "B", List.of(20L, 30L, 40L));

        when(capabilityRepositoryPort.findById(eq(1L))).thenReturn(Mono.just(target));
        when(capabilityRepositoryPort.findAll()).thenReturn(Flux.just(target, other));
        when(capabilityRepositoryPort.deleteById(eq(1L))).thenReturn(Mono.empty());
        when(technologyCommandPort.deleteByIds(eq(List.of(10L)))).thenReturn(Mono.empty());

        StepVerifier.create(deleteCapabilityService.deleteById(1L))
                .verifyComplete();

        verify(capabilityRepositoryPort).deleteById(1L);
        verify(technologyCommandPort).deleteByIds(List.of(10L));
    }

    @Test
    void deleteByIdShouldFailWhenCapabilityNotFound() {
        when(capabilityRepositoryPort.findById(eq(999L))).thenReturn(Mono.empty());

        StepVerifier.create(deleteCapabilityService.deleteById(999L))
                .expectErrorMatches(error ->
                        error instanceof NotFoundException
                                && error.getMessage().equals("Capability not found"))
                .verify();
    }

    @Test
    void deleteByIdShouldFailWhenIdIsInvalid() {
        StepVerifier.create(deleteCapabilityService.deleteById(0L))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Capability id must be greater than 0"))
                .verify();
    }
}
