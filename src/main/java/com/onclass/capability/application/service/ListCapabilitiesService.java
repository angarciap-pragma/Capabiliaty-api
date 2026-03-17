package com.onclass.capability.application.service;

import com.onclass.capability.application.mapper.CapabilityPageMapper;
import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.model.CapabilityListCriteria;
import com.onclass.capability.domain.model.CapabilityPage;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Implementa el caso de uso de listado paginado y enriquecido de capacidades.
 */
@RequiredArgsConstructor
public class ListCapabilitiesService implements ListCapabilitiesUseCase {

    private final CapabilityRepositoryPort capabilityRepositoryPort;
    private final TechnologyQueryPort technologyQueryPort;
    private final CapabilityPageMapper capabilityPageMapper;

    @Override
    public Mono<CapabilityPage> listCapabilities(int page, int size, String sortBy, String direction) { // Ejecuta el caso de uso para listar capacidades de forma paginada y ordenada.
        CapabilityListCriteria criteria = new CapabilityListCriteria(page, size, sortBy, direction); // Crea un objeto que encapsula y valida los criterios de paginacion y ordenamiento.

        return capabilityRepositoryPort.count() // Consulta cuantas capacidades existen en total en la base de datos.
                .zipWith( // Combina el resultado del total con el contenido de la pagina solicitada.
                        capabilityRepositoryPort.findPage(criteria.page(), criteria.size(), criteria.sortBy(), criteria.direction()) // Consulta en persistencia solo la pagina requerida.
                                .collectList() // Convierte el Flux<Capability> de la pagina en un Mono<List<Capability>>.
                )
                .flatMap(tuple -> { // Recibe ambos resultados juntos para continuar armando la respuesta.
                    long totalElements = tuple.getT1(); // Extrae del tuple la cantidad total de capacidades existentes.
                    List<Capability> pageContent = tuple.getT2(); // Extrae del tuple la lista de capacidades de la pagina solicitada.

                    List<Long> technologyIds = pageContent.stream() // Recorre cada capacidad de la pagina actual.
                            .map(Capability::getTechnologyIds) // Obtiene la lista de ids de tecnologias asociadas a cada capacidad.
                            .flatMap(List::stream) // Aplana todas esas listas en un solo flujo de ids.
                            .distinct() // Elimina ids repetidos para no consultar la misma tecnologia varias veces.
                            .toList(); // Convierte el resultado final a una lista.

                    return technologyQueryPort.findByIds(technologyIds) // Consulta las tecnologias asociadas a las capacidades de la pagina.
                            .defaultIfEmpty(List.of()) // Si no llega ninguna tecnologia, usa lista vacia para no romper el flujo.
                            .map(technologies -> capabilityPageMapper.toPage( // Convierte toda la informacion en la respuesta final paginada.
                                    pageContent, // Contenido de capacidades de la pagina actual.
                                    page, // Numero de pagina solicitado.
                                    size, // Tamano de pagina solicitado.
                                    totalElements, // Total de elementos en toda la tabla.
                                    criteria.sortBy(), // Campo real de ordenamiento validado.
                                    criteria.direction(), // Direccion real de ordenamiento validada.
                                    technologies // Tecnologias resumidas necesarias para enriquecer la respuesta.
                            ));
                });
    }
}
