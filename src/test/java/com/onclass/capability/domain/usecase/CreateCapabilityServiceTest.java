package com.onclass.capability.domain.usecase;

import com.onclass.capability.application.service.CreateCapabilityService;
import com.onclass.capability.domain.exception.ConflictException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba reglas de negocio del caso de uso de capacidades.
@ExtendWith(MockitoExtension.class)
class CreateCapabilityServiceTest {

    // Define el mock del puerto de persistencia.
    @Mock
    private CapabilityRepositoryPort capabilityRepositoryPort;

    // Define la instancia del caso de uso a probar.
    private CreateCapabilityService createCapabilityService;

    // Inicializa el caso de uso antes de cada test.
    @BeforeEach
    void setUp() {
        // Crea el caso de uso con dependencia mockeada.
        createCapabilityService = new CreateCapabilityService(capabilityRepositoryPort);
    }

    // Verifica que se registre una capacidad valida.
    @Test
    void createCapabilityShouldSaveWhenNameIsAvailable() {
        // Crea el modelo de entrada con espacios para validar trim.
        Capability request = Capability.create("  Backend  ", "  Backend role  ", List.of(1L, 2L, 3L));
        // Define que el nombre no existe en persistencia.
        when(capabilityRepositoryPort.existsByNormalizedName(eq("backend"))).thenReturn(Mono.just(false));
        // Define respuesta de guardado simulado.
        when(capabilityRepositoryPort.save(any(Capability.class)))
                .thenReturn(Mono.just(Capability.rehydrate(1L, "Backend", "Backend role", List.of(1L, 2L, 3L))));

        // Ejecuta el caso de uso y valida el resultado esperado.
        StepVerifier.create(createCapabilityService.createCapability(request))
                .expectNextMatches(saved ->
                        saved.getId().equals(1L)
                                && saved.getName().equals("Backend")
                                && saved.getDescription().equals("Backend role")
                                && saved.getTechnologyIds().equals(List.of(1L, 2L, 3L)))
                .verifyComplete();

        // Verifica que se consulto existencia por nombre normalizado.
        verify(capabilityRepositoryPort).existsByNormalizedName("backend");
        // Verifica que se ejecuto el guardado.
        verify(capabilityRepositoryPort).save(any(Capability.class));
    }

    // Verifica que no permita registrar nombres repetidos.
    @Test
    void createCapabilityShouldFailWhenNameAlreadyExists() {
        // Crea el modelo de entrada.
        Capability request = Capability.create("Backend", "Backend role", List.of(1L, 2L, 3L));
        // Define que el nombre ya existe.
        when(capabilityRepositoryPort.existsByNormalizedName(eq("backend"))).thenReturn(Mono.just(true));

        // Ejecuta el caso de uso y valida el error esperado.
        StepVerifier.create(createCapabilityService.createCapability(request))
                .expectErrorMatches(error ->
                        error instanceof ConflictException
                                && error.getMessage().equals("Capability name already exists"))
                .verify();
    }

    // Verifica que no se permita payload nulo.
    @Test
    void createCapabilityShouldFailWhenPayloadIsNull() {
        StepVerifier.create(createCapabilityService.createCapability(null))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Capability payload is required"))
                .verify();
    }

    // Verifica que el id no se permita en el flujo de creacion.
    @Test
    void createCapabilityShouldFailWhenIdIsProvided() {
        Capability request = Capability.rehydrate(10L, "Backend", "Backend role", List.of(1L, 2L, 3L));

        StepVerifier.create(createCapabilityService.createCapability(request))
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Capability id must be null for creation"))
                .verify();
    }
}
