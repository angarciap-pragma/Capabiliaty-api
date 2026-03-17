package com.onclass.capability.infrastructure.output.webclient;

import com.onclass.capability.domain.model.TechnologySummary;
import com.onclass.capability.domain.port.TechnologyCommandPort;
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
public class TechnologyQueryAdapter implements TechnologyQueryPort, TechnologyCommandPort {

    private final WebClient.Builder webClientBuilder;

    @Value("${technology.api.base-url:http://localhost:8080}")
    private String technologyApiBaseUrl;

    @Override
    public Mono<List<TechnologySummary>> findByIds(List<Long> ids) { // Busca varias tecnologias por id.
        if (ids == null || ids.isEmpty()) { // Verifica si no hay ids por consultar.
            return Mono.just(List.of()); // Devuelve una lista vacia para evitar llamadas innecesarias.
        }

        WebClient webClient = webClientBuilder.baseUrl(technologyApiBaseUrl).build(); // Construye el cliente apuntando a la API externa.
        return Flux.fromIterable(ids) // Recorre los ids recibidos uno por uno.
                .flatMap(id -> webClient.get() // Dispara una llamada GET por cada id.
                        .uri("/api/v1/technologies/{id}", id) // Construye la ruta concreta del recurso.
                        .retrieve() // Ejecuta la llamada y prepara la extraccion del cuerpo.
                        .bodyToMono(TechnologyApiResponse.class) // Deserializa la respuesta externa al record interno.
                        .map(response -> new TechnologySummary(response.id(), response.name())) // Convierte la respuesta externa al modelo del dominio.
                        .onErrorResume(error -> { // Maneja errores de consulta individual sin tumbar toda la lista.
                            log.warn("Unable to resolve technology id={} from technology-api: {}", id, error.getMessage()); // Registra el fallo puntual.
                            return Mono.just(new TechnologySummary(id, "Unknown")); // Usa un valor de respaldo si la tecnologia no se pudo resolver.
                        }))
                .collectList(); // Agrupa todas las tecnologias resueltas en una sola lista.
    }

    private record TechnologyApiResponse(Long id, String name) { // Modela la respuesta minima esperada de la API externa.
    }

    @Override
    public Mono<Void> deleteByIds(List<Long> technologyIds) {
        if (technologyIds == null || technologyIds.isEmpty()) {
            return Mono.empty();
        }

        WebClient webClient = webClientBuilder.baseUrl(technologyApiBaseUrl).build();
        log.debug("Deleting orphan technologies in technology-api. ids={}", technologyIds);

        return Flux.fromIterable(technologyIds)
                .concatMap(id -> webClient.delete()
                        .uri("/api/v1/technologies/{id}", id)
                        .retrieve()
                        .toBodilessEntity()
                        .doOnNext(response -> log.info(
                                "Delete technology request completed for id={} status={}",
                                id,
                                response.getStatusCode()
                        )))
                .then();
    }
}
