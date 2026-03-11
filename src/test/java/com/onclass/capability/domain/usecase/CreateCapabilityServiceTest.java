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

import static org.mockito.ArgumentMatchers.any; // Importa matcher para cualquier instancia.
import static org.mockito.ArgumentMatchers.eq; // Importa matcher para comparar igualdad exacta.
import static org.mockito.Mockito.verify; // Importa verificacion de interacciones con mocks.
import static org.mockito.Mockito.when; // Importa configuracion de comportamiento de mocks.

// Prueba reglas de negocio del caso de uso de capacidades.
@ExtendWith(MockitoExtension.class)
class CreateCapabilityServiceTest {

    // Define el mock del puerto de persistencia.
    @Mock // Crea un doble de prueba del repositorio para controlar sus respuestas.
    private CapabilityRepositoryPort capabilityRepositoryPort;

    // Define la instancia del caso de uso a probar.
    private CreateCapabilityService createCapabilityService; // Guarda el servicio real que sera probado.

    // Inicializa el caso de uso antes de cada test.
    @BeforeEach // Indica que este metodo corre antes de cada test.
    void setUp() { // Prepara el estado base comun para todas las pruebas.
        // Crea el caso de uso con dependencia mockeada.
        createCapabilityService = new CreateCapabilityService(capabilityRepositoryPort); // Inyecta el mock en el servicio real.
    }

    // Verifica que se registre una capacidad valida.
    @Test // Marca este metodo como caso de prueba.
    void createCapabilityShouldSaveWhenNameIsAvailable() { // Valida el flujo exitoso de creacion.
        // Crea el modelo de entrada con espacios para validar normalizacion de unicidad.
        Capability request = Capability.create("  Backend  ", "  Backend role  ", List.of(1L, 2L, 3L)); // Construye la capacidad de entrada.
        // Define que el nombre no existe en persistencia.
        when(capabilityRepositoryPort.existsByNormalizedName(eq("backend"))).thenReturn(Mono.just(false)); // Simula que no hay duplicado.
        // Define respuesta de guardado simulado.
        when(capabilityRepositoryPort.save(any(Capability.class))) // Intercepta el guardado de cualquier Capability.
                .thenReturn(Mono.just(Capability.rehydrate(1L, "  Backend  ", "  Backend role  ", List.of(1L, 2L, 3L)))); // Simula una entidad ya persistida con id.

        // Ejecuta el caso de uso y valida el resultado esperado.
        StepVerifier.create(createCapabilityService.createCapability(request)) // Ejecuta el flujo reactivo del caso de uso.
                .expectNextMatches(saved ->
                                saved.getId().equals(1L)
                                && saved.getName().equals("Backend")
                                && saved.getDescription().equals("Backend role")
                                && saved.getTechnologyIds().equals(List.of(1L, 2L, 3L))) // Verifica que el objeto emitido tenga el contenido esperado.
                .verifyComplete(); // Verifica que el flujo termine correctamente sin errores.

        // Verifica que se consulto existencia por nombre normalizado.
        verify(capabilityRepositoryPort).existsByNormalizedName("backend"); // Confirma la validacion de unicidad.
        // Verifica que se ejecuto el guardado.
        verify(capabilityRepositoryPort).save(any(Capability.class)); // Confirma que se llamo al guardado.
    }

    // Verifica que no permita registrar nombres repetidos.
    @Test // Marca este metodo como caso de prueba.
    void createCapabilityShouldFailWhenNameAlreadyExists() { // Valida el flujo de conflicto por nombre duplicado.
        // Crea el modelo de entrada.
        Capability request = Capability.create("Backend", "Backend role", List.of(1L, 2L, 3L)); // Construye la capacidad de entrada.
        // Define que el nombre ya existe.
        when(capabilityRepositoryPort.existsByNormalizedName(eq("backend"))).thenReturn(Mono.just(true)); // Simula que ya existe una capacidad con ese nombre.
        when(capabilityRepositoryPort.save(any(Capability.class)))
                .thenReturn(Mono.just(Capability.rehydrate(99L, "Backend", "Backend role", List.of(1L, 2L, 3L)))); // Define un valor de respaldo para evitar NPE al construir el flujo.

        // Ejecuta el caso de uso y valida el error esperado.
        StepVerifier.create(createCapabilityService.createCapability(request)) // Ejecuta el flujo reactivo del caso de uso.
                .expectErrorMatches(error ->
                        error instanceof ConflictException
                                && error.getMessage().equals("Capability name already exists")) // Verifica tipo y mensaje del error.
                .verify(); // Confirma que el flujo finaliza con error.
    }

    // Verifica que no se permita payload nulo.
    @Test // Marca este metodo como caso de prueba.
    void createCapabilityShouldFailWhenPayloadIsNull() { // Valida que no se acepte una capacidad nula.
        StepVerifier.create(createCapabilityService.createCapability(null)) // Ejecuta el flujo con entrada nula.
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Capability payload is required")) // Verifica tipo y mensaje del error.
                .verify(); // Confirma que el flujo finaliza con error.
    }

    // Verifica que el id no se permita en el flujo de creacion.
    @Test // Marca este metodo como caso de prueba.
    void createCapabilityShouldFailWhenIdIsProvided() { // Valida que no se reciba id en una creacion.
        Capability request = Capability.rehydrate(10L, "Backend", "Backend role", List.of(1L, 2L, 3L)); // Construye una capacidad rehidratada con id.

        StepVerifier.create(createCapabilityService.createCapability(request)) // Ejecuta el flujo con una capacidad invalida para creacion.
                .expectErrorMatches(error ->
                        error instanceof ValidationException
                                && error.getMessage().equals("Capability id must be null for creation")) // Verifica tipo y mensaje del error.
                .verify(); // Confirma que el flujo finaliza con error.
    }
}
