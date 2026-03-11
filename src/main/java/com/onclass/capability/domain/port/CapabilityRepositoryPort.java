package com.onclass.capability.domain.port;

import com.onclass.capability.domain.model.Capability;
import reactor.core.publisher.Flux; // Representa secuencias reactivas de multiples elementos.
import reactor.core.publisher.Mono; // Representa secuencias reactivas de cero o un elemento.

public interface CapabilityRepositoryPort {

    Mono<Capability> save(Capability capability); // Guarda una capacidad y retorna el resultado persistido.

    Mono<Boolean> existsByNormalizedName(String normalizedName); // Consulta si ya existe una capacidad con el nombre normalizado.

    Flux<Capability> findPage(int page, int size, String sortBy, String direction);//trae solo la pagina

    Mono<Long> count();//para construir solo CapabilaityPage
}
