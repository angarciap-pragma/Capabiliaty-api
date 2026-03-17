package com.onclass.capability.infrastructure.input.rest.handler;

import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.usecase.DeleteCapabilityUseCase;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import com.onclass.capability.infrastructure.input.rest.dto.request.CreateCapabilityRequest;
import com.onclass.capability.infrastructure.input.rest.mapper.CapabilityRestMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Gestiona las peticiones HTTP reactivas del modulo de capacidades.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityHandler {

    private final CreateCapabilityUseCase createCapabilityUseCase;
    private final DeleteCapabilityUseCase deleteCapabilityUseCase;
    private final ListCapabilitiesUseCase listCapabilitiesUseCase;
    private final CapabilityRestMapper capabilityRestMapper;
    private final Validator validator;

    public Mono<ServerResponse> createCapability(ServerRequest request) {
        return request.bodyToMono(CreateCapabilityRequest.class)
                .switchIfEmpty(Mono.error(new ValidationException("Capability payload is required")))
                .doOnNext(this::validateRequest)
                .doOnNext(validRequest -> log.info("Creating capability with name='{}'", validRequest.name()))
                .map(capabilityRestMapper::toDomain)
                .flatMap(createCapabilityUseCase::createCapability)
                .map(capabilityRestMapper::toResponse)
                .doOnNext(response -> log.info("Capability created successfully with id={}", response.id()))
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    /**
     * Atiende la peticion HTTP para listar capacidades de forma paginada y ordenada.
     *
     * @param request peticion HTTP con query params de pagina, size, sortBy y direction.
     * @return respuesta HTTP 200 con la pagina de capacidades.
     */
    public Mono<ServerResponse> listCapabilities(ServerRequest request) {
        int page = parseIntegerQueryParam(request, "page", 0); // Obtiene el numero de pagina o usa 0 por defecto.
        int size = parseIntegerQueryParam(request, "size", 10); // Obtiene el tamano de pagina o usa 10 por defecto.
        String sortBy = request.queryParam("sortBy").orElse("name"); // Obtiene el criterio de ordenamiento o usa name por defecto.
        String direction = request.queryParam("direction").orElse("asc"); // Obtiene la direccion del ordenamiento o usa asc por defecto.

        return listCapabilitiesUseCase.listCapabilities(page, size, sortBy, direction) // Ejecuta el caso de uso que retorna la pagina de capacidades.
                .flatMap(response -> ServerResponse.ok() // Construye una respuesta HTTP 200 OK.
                        .contentType(MediaType.APPLICATION_JSON) // Define el contenido de salida como JSON.
                        .bodyValue(response)); // Inserta la pagina en el cuerpo de la respuesta.
    }

    /**
     * Atiende la peticion HTTP para eliminar una capacidad por id.
     *
     * @param request peticion HTTP con el id de la capacidad en la ruta.
     * @return respuesta HTTP 204 cuando la capacidad se elimina correctamente.
     */
    public Mono<ServerResponse> deleteCapabilityById(ServerRequest request) {
        Long capabilityId = parseCapabilityId(request.pathVariable("id")); // Convierte el id recibido en la ruta a tipo Long y valida formato.

        return deleteCapabilityUseCase.deleteById(capabilityId) // Ejecuta el caso de uso de eliminacion de la capacidad.
                .then(ServerResponse.noContent().build()); // Retorna una respuesta HTTP 204 No Content sin cuerpo.
    }

    /**
     * Convierte un query param a entero y valida que tenga formato numerico.
     *
     * @param request peticion HTTP que contiene los query params.
     * @param paramName nombre del parametro que se desea leer.
     * @param defaultValue valor por defecto si el parametro no fue enviado.
     * @return valor entero convertido.
     */
    private int parseIntegerQueryParam(ServerRequest request, String paramName, int defaultValue) {
        String rawValue = request.queryParam(paramName).orElse(String.valueOf(defaultValue)); // Lee el valor del query param o usa el valor por defecto.
        try {
            return Integer.parseInt(rawValue); // Intenta convertir el texto a entero.
        } catch (NumberFormatException exception) {
            throw new ValidationException("Query param '" + paramName + "' must be numeric"); // Lanza error si el valor no es numerico.
        }
    }

    /**
     * Convierte el id recibido en la ruta a Long y valida que sea numerico.
     *
     * @param id valor textual recibido como path variable.
     * @return id convertido a Long.
     */
    private Long parseCapabilityId(String id) {
        try {
            return Long.parseLong(id); // Intenta convertir el texto recibido a Long.
        } catch (NumberFormatException exception) {
            throw new ValidationException("Capability id must be numeric"); // Lanza error si el id no tiene formato numerico.
        }
    }

    /**
     * Ejecuta Bean Validation sobre el request de creacion.
     *
     * @param request DTO de entrada a validar.
     */
    private void validateRequest(CreateCapabilityRequest request) {
        var violations = validator.validate(request); // Ejecuta las validaciones declaradas en el DTO.
        if (!violations.isEmpty()) {
            String message = violations.stream() // Convierte las violaciones en un flujo para procesarlas.
                    .map(ConstraintViolation::getMessage) // Extrae el mensaje de cada violacion.
                    .sorted() // Ordena alfabeticamente los mensajes.
                    .collect(Collectors.joining(", ")); // Une todos los mensajes en un solo texto separado por comas.
            throw new ValidationException(message); // Lanza una excepcion de validacion con el detalle consolidado.
        }
    }
}
