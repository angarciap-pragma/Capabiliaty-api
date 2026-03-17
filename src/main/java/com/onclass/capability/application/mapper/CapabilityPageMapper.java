package com.onclass.capability.application.mapper;

import com.onclass.capability.domain.model.Capability;
import com.onclass.capability.domain.model.CapabilityListItem;
import com.onclass.capability.domain.model.CapabilityPage;
import com.onclass.capability.domain.model.TechnologySummary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Convierte el resultado del dominio en una pagina enriquecida para exponer por HTTP.
 */
@Component
public class CapabilityPageMapper {

    public CapabilityPage toPage( // Construye el objeto CapabilityPage que se devuelve al cliente.
                                   List<Capability> pageContent, // Capacidades de la pagina actual.
                                   int page, // Numero de pagina solicitado.
                                   int size, // Tamano de pagina solicitado.
                                   long totalElements, // Total de capacidades existentes.
                                   String sortBy, // Criterio de orden aplicado.
                                   String direction, // Direccion de orden aplicada.
                                   List<TechnologySummary> technologies // Tecnologias recuperadas para enriquecer la respuesta.
    ) {
        Map<Long, TechnologySummary> technologiesById = technologies.stream() // Recorre cada tecnologia consultada.
                .collect(Collectors.toMap( // Convierte la lista de tecnologias en un mapa por id.
                        TechnologySummary::id, // Usa el id como clave del mapa.
                        Function.identity(), // Usa el mismo objeto TechnologySummary como valor.
                        (left, right) -> left // Si hay ids duplicados, conserva el primero.
                ));

        List<CapabilityListItem> content = pageContent.stream() // Recorre cada capacidad de la pagina.
                .map(capability -> new CapabilityListItem( // Convierte cada capacidad a su DTO de salida.
                        capability.getId(), // Copia el id de la capacidad.
                        capability.getName(), // Copia el nombre de la capacidad.
                        capability.getDescription(), // Copia la descripcion de la capacidad.
                        capability.getTechnologyIds().stream() // Recorre los ids de tecnologias asociados a la capacidad.
                                .map(id -> technologiesById.getOrDefault( // Busca cada tecnologia en el mapa por id.
                                        id, // Usa el id actual como clave de busqueda.
                                        new TechnologySummary(id, "Unknown") // Si no existe, crea un valor por defecto.
                                ))
                                .toList() // Materializa la lista de tecnologias de la capacidad.
                ))
                .toList(); // Materializa el contenido final de la pagina.

        int totalPages = totalElements == 0 // Evalua si no hay elementos en total.
                ? 0 // Si no hay elementos, no hay paginas.
                : (int) Math.ceil((double) totalElements / size); // Si hay elementos, calcula el total de paginas.

        return new CapabilityPage( // Crea el objeto paginado que se enviara como respuesta.
                content, // Contenido transformado de la pagina actual.
                page, // Numero de pagina solicitado.
                size, // Tamano de pagina utilizado.
                totalElements, // Total de elementos existentes.
                totalPages, // Total de paginas calculadas.
                sortBy, // Criterio de orden aplicado.
                direction // Direccion de orden aplicada.
        );
    }
}
