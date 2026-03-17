package com.onclass.capability.domain.port;

import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Define las operaciones de comando hacia technology-api necesarias para la HU 6.
 */
public interface TechnologyCommandPort {

    /**
     * Elimina las tecnologias indicadas por id.
     *
     * @param technologyIds ids de tecnologias a eliminar.
     * @return senal de finalizacion del proceso remoto.
     */
    Mono<Void> deleteByIds(List<Long> technologyIds);
}
