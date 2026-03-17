package com.onclass.capability.domain.usecase;

import reactor.core.publisher.Mono;

/**
 * Expone el caso de uso de eliminacion de capacidades y sus tecnologias huerfanas.
 */
public interface DeleteCapabilityUseCase {

    /**
     * Elimina una capacidad por id.
     *
     * @param id identificador de la capacidad.
     * @return senal reactiva de finalizacion.
     */
    Mono<Void> deleteById(Long id);
}
