package com.onclass.capability.domain.usecase; // Define los casos de uso del dominio.

import com.onclass.capability.domain.model.CapabilityPage; // Importa el modelo de pagina de capacidades.
import reactor.core.publisher.Mono; // Permite devolver el resultado en forma reactiva.

/**
 * Declara el caso de uso para listar capacidades de forma paginada.
 */
public interface ListCapabilitiesUseCase { // Contrato del caso de uso para listar capacidades.

    Mono<CapabilityPage> listCapabilities(int page, int size, String sortBy, String direction); // Ejecuta la busqueda paginada y ordenada.
}
