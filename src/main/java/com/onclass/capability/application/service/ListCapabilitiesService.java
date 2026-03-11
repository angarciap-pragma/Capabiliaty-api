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

@RequiredArgsConstructor
public class ListCapabilitiesService implements ListCapabilitiesUseCase {

    private final CapabilityRepositoryPort capabilityRepositoryPort;
    private final TechnologyQueryPort technologyQueryPort;
    private final CapabilityPageMapper capabilityPageMapper;
    @Override
    public Mono<CapabilityPage> listCapabilities(int page, int size, String sortBy, String direction) { // Orquesta el listado paginado y enriquecido.
        CapabilityListCriteria criteria = new CapabilityListCriteria(page, size, sortBy, direction);// Valida que page y size tengan valores aceptables.

        return capabilityRepositoryPort.count() // Consulta cuantas capacidades existen en total.
                .zipWith( // Combina el total con la pagina de datos solicitada.
                        capabilityRepositoryPort.findPage(criteria.page(), criteria.page(), criteria.sortBy(), criteria.direction()) // Consulta solo la pagina actual desde persistencia.
                                .collectList() // Materializa el Flux de la pagina en una lista para armar la respuesta final.
                )
                .flatMap(tuple -> { // Continúa cuando ya tiene total y contenido de la pagina.
                    long totalElements = tuple.getT1(); // Extrae el total de capacidades existentes.
                    List<Capability> pageContent = tuple.getT2(); // Extrae la lista de capacidades de la pagina actual.

                    List<Long> technologyIds = pageContent.stream() // Recorre cada capacidad de la pagina.
                            .map(Capability::getTechnologyIds) // Obtiene la lista de ids de tecnologia de cada capacidad.
                            .flatMap(List::stream) // Aplana todas las listas en un solo stream de ids.
                            .distinct() // Elimina ids repetidos para no consultar dos veces la misma tecnologia.
                            .toList(); // Materializa los ids unicos en una lista.

                    return technologyQueryPort.findByIds(technologyIds) // Consulta los datos de las tecnologias asociadas a la pagina.
                            .defaultIfEmpty(List.of()) // Si no hay tecnologias, usa una lista vacia para no romper el flujo.
                            .map(technologies -> capabilityPageMapper.toPage( // Convierte capacidades y tecnologias en la respuesta paginada final.
                                    pageContent, // Contenido de la pagina actual.
                                    page, // Numero de pagina solicitado.
                                    size, // Tamano de pagina solicitado.
                                    totalElements, // Cantidad total de capacidades existentes.
                                    criteria.sortBy(), // Criterio de orden aplicado.
                                    criteria.direction(), // Direccion de orden aplicada.
                                    technologies // Datos enriquecidos de tecnologias.
                            ));
                });
    }

}
