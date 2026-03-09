package com.onclass.capability.domain.usecase;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCapabilitiesServiceTest {

    @Mock
    private CapabilityRepositoryPort capabilityRepositoryPort;

    @Mock
    private TechnologyQueryPort technologyQueryPort;

    private ListCapabilitiesService listCapabilitiesService;

    @BeforeEach
    void setUp() {
        listCapabilitiesService = new ListCapabilitiesService(capabilityRepositoryPort, technologyQueryPort);
    }

    @Test
    void listCapabilitiesShouldReturnPagedAndSortedByNameAsc() {
        Capability backend = Capability.rehydrate(1L, "Backend", "Backend role", List.of(1L, 2L, 3L));
        Capability qa = Capability.rehydrate(2L, "QA", "QA role", List.of(4L, 5L, 6L));
        Capability devops = Capability.rehydrate(3L, "DevOps", "DevOps role", List.of(7L, 8L, 9L));

        when(capabilityRepositoryPort.findAll()).thenReturn(Flux.just(qa, backend, devops));
        when(technologyQueryPort.findByIds(anyList())).thenReturn(Mono.just(List.of(
                new TechnologySummary(1L, "Java"),
                new TechnologySummary(2L, "Spring Boot"),
                new TechnologySummary(3L, "JUnit"),
                new TechnologySummary(7L, "Docker"),
                new TechnologySummary(8L, "Kubernetes"),
                new TechnologySummary(9L, "GitHub Actions")
        )));

        StepVerifier.create(listCapabilitiesService.listCapabilities(0, 2, "name", "asc"))
                .expectNextMatches(page ->
                        page.content().size() == 2
                                && page.totalElements() == 3
                                && page.totalPages() == 2
                                && "Backend".equals(page.content().get(0).name())
                                && "DevOps".equals(page.content().get(1).name()))
                .verifyComplete();
    }

    @Test
    void listCapabilitiesShouldFailWhenSortByIsInvalid() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> listCapabilitiesService.listCapabilities(0, 10, "invalid", "asc")
        );

        assertEquals("SortBy must be 'name' or 'technologyCount'", exception.getMessage());
    }
}
