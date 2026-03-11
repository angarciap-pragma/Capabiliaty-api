package com.onclass.capability.domain.port;

import com.onclass.capability.domain.model.TechnologySummary;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyQueryPort {

    Mono<List<TechnologySummary>> findByIds(List<Long> ids); // Busca un conjunto de tecnologias por sus ids.
}
