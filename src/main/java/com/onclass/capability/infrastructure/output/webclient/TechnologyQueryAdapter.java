package com.onclass.capability.infrastructure.output.webclient;

import com.onclass.capability.domain.model.TechnologySummary;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class TechnologyQueryAdapter implements TechnologyQueryPort {

    private final WebClient.Builder webClientBuilder;

    @Value("${technology.api.base-url:http://localhost:8080}")
    private String technologyApiBaseUrl;

    @Override
    public Mono<List<TechnologySummary>> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Mono.just(List.of());
        }

        WebClient webClient = webClientBuilder.baseUrl(technologyApiBaseUrl).build();
        return Flux.fromIterable(ids)
                .flatMap(id -> webClient.get()
                        .uri("/api/v1/technologies/{id}", id)
                        .retrieve()
                        .bodyToMono(TechnologyApiResponse.class)
                        .map(response -> new TechnologySummary(response.id(), response.name()))
                        .onErrorResume(error -> {
                            log.warn("Unable to resolve technology id={} from technology-api: {}", id, error.getMessage());
                            return Mono.just(new TechnologySummary(id, "Unknown"));
                        }))
                .collectList();
    }

    private record TechnologyApiResponse(Long id, String name) {
    }
}
