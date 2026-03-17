package com.onclass.capability.domain.usecase;

import com.onclass.capability.application.mapper.CapabilityPageMapper;
import com.onclass.capability.application.service.ListCapabilitiesService;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.model.TechnologySummary;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals; // Importa la asercion de igualdad.
import static org.junit.jupiter.api.Assertions.assertThrows; // Importa la asercion para excepciones.
import static org.mockito.ArgumentMatchers.anyList; // Importa matcher para cualquier lista.
import static org.mockito.Mockito.when; // Importa configuracion de comportamiento de mocks.

@ExtendWith(MockitoExtension.class) // Activa la integracion de Mockito con JUnit 5.
class ListCapabilitiesServiceTest {

    @Mock // Crea un mock del puerto de capacidades.
    private CapabilityRepositoryPort capabilityRepositoryPort;

    @Mock // Crea un mock del puerto de tecnologias.
    private TechnologyQueryPort technologyQueryPort;

    private ListCapabilitiesService listCapabilitiesService; // Guarda el servicio real que se va a probar.

    @BeforeEach // Indica que este metodo corre antes de cada test.
    void setUp() { // Prepara el estado base comun para todas las pruebas.
        listCapabilitiesService = new ListCapabilitiesService(capabilityRepositoryPort, technologyQueryPort, new CapabilityPageMapper()); // Inyecta los mocks en el servicio real.
    }

    @Test // Marca este metodo como caso de prueba.
    void listCapabilitiesShouldReturnPagedAndSortedByNameAsc() { // Valida que el listado devuelva una pagina ordenada por nombre ascendente.
        Capability backend = Capability.rehydrate(1L, "Backend", "Backend role", List.of(1L, 2L, 3L)); // Construye la capacidad Backend.
        Capability qa = Capability.rehydrate(2L, "QA", "QA role", List.of(4L, 5L, 6L)); // Construye la capacidad QA.
        Capability devops = Capability.rehydrate(3L, "DevOps", "DevOps role", List.of(7L, 8L, 9L)); // Construye la capacidad DevOps.

        when(capabilityRepositoryPort.count()).thenReturn(Mono.just(3L)); // Simula que existen tres capacidades en total.
        when(capabilityRepositoryPort.findPage(0, 2, "name", "asc")).thenReturn(Flux.just(backend, devops)); // Simula la pagina ya ordenada y paginada desde persistencia.
        when(technologyQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of( // Simula el enriquecimiento de tecnologias consultadas externamente.
                new TechnologySummary(1L, "Java"), // Define el resumen de la tecnologia 1.
                new TechnologySummary(2L, "Spring Boot"), // Define el resumen de la tecnologia 2.
                new TechnologySummary(3L, "JUnit"), // Define el resumen de la tecnologia 3.
                new TechnologySummary(7L, "Docker"), // Define el resumen de la tecnologia 7.
                new TechnologySummary(8L, "Kubernetes"), // Define el resumen de la tecnologia 8.
                new TechnologySummary(9L, "GitHub Actions") // Define el resumen de la tecnologia 9.
        )));

        StepVerifier.create(listCapabilitiesService.listCapabilities(0, 2, "name", "asc")) // Ejecuta el flujo reactivo del listado.
                .expectNextMatches(page ->
                        page.content().size() == 2
                                && page.totalElements() == 3
                                && page.totalPages() == 2
                                && "Backend".equals(page.content().get(0).name())
                                && "DevOps".equals(page.content().get(1).name())
                                && "Java".equals(page.content().get(0).technologies().get(0).name())) // Verifica paginacion, orden y enriquecimiento de tecnologias.
                .verifyComplete(); // Verifica que el flujo termine correctamente sin errores.
    }

    @Test
    void listCapabilitiesShouldReturnPagedAndSortedByTechnologyCountDesc() {
        Capability devops = Capability.rehydrate(3L, "DevOps", "DevOps role", List.of(7L, 8L, 9L, 10L));
        Capability backend = Capability.rehydrate(1L, "Backend", "Backend role", List.of(1L, 2L, 3L));

        when(capabilityRepositoryPort.count()).thenReturn(Mono.just(2L));
        when(capabilityRepositoryPort.findPage(0, 2, "technologyCount", "desc")).thenReturn(Flux.just(devops, backend));
        when(technologyQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of(
                new TechnologySummary(1L, "Java"),
                new TechnologySummary(2L, "Spring Boot"),
                new TechnologySummary(3L, "JUnit"),
                new TechnologySummary(7L, "Docker"),
                new TechnologySummary(8L, "Kubernetes"),
                new TechnologySummary(9L, "GitHub Actions"),
                new TechnologySummary(10L, "Terraform")
        )));

        StepVerifier.create(listCapabilitiesService.listCapabilities(0, 2, "technologyCount", "desc"))
                .expectNextMatches(page ->
                        page.content().size() == 2
                                && page.totalElements() == 2
                                && page.totalPages() == 1
                                && "technologyCount".equals(page.sortBy())
                                && "desc".equals(page.direction())
                                && "DevOps".equals(page.content().get(0).name())
                                && page.content().get(0).technologies().size() == 4)
                .verifyComplete();
    }

    @Test // Marca este metodo como caso de prueba.
    void listCapabilitiesShouldFailWhenSortByIsInvalid() { // Valida que falle si el criterio de orden no es soportado.
        ValidationException exception = assertThrows( // Ejecuta el metodo esperando una excepcion de validacion.
                ValidationException.class,
                () -> listCapabilitiesService.listCapabilities(0, 10, "invalid", "asc")
        );

        assertEquals("SortBy must be 'name' or 'technologyCount'", exception.getMessage()); // Verifica el mensaje exacto del error.
    }

    @Test
    void listCapabilitiesShouldFailWhenDirectionIsInvalid() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> listCapabilitiesService.listCapabilities(0, 10, "name", "sideways")
        );

        assertEquals("Direction must be 'asc' or 'desc'", exception.getMessage());
    }
}
