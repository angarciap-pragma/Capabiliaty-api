package com.onclass.capability.infrastructure.input.rest.handler;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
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

import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class CapabilityHandler {

    private final CreateCapabilityUseCase createCapabilityUseCase;
    private final ListCapabilitiesUseCase listCapabilitiesUseCase;
    private final CapabilityRestMapper capabilityRestMapper;
    private final Validator validator;

    public Mono<ServerResponse> createCapability(ServerRequest request) { // Atiende el POST de creacion de capacidades.
        return request.bodyToMono(CreateCapabilityRequest.class) // Lee y deserializa el cuerpo HTTP.
                .switchIfEmpty(Mono.error(new ValidationException("Capability payload is required"))) // Falla si el cuerpo llega vacio.
                .doOnNext(validRequest -> log.info("Creating capability with name='{}'", validRequest.name())) // Registra el nombre solicitado.
                .map(capabilityRestMapper::toDomain) // Convierte el request al agregado de dominio.
                .flatMap(createCapabilityUseCase::createCapability) // Ejecuta el caso de uso de creacion.
                .map(capabilityRestMapper::toResponse) // Convierte el agregado persistido al DTO de salida.
                .doOnNext(response -> log.info("Capability created successfully with id={}", response.id())) // Registra el id generado.
                .flatMap(response -> ServerResponse.status(201) // Construye la respuesta HTTP 201.
                        .contentType(MediaType.APPLICATION_JSON) // Marca la respuesta como JSON.
                        .bodyValue(response)); // Inserta el DTO de salida en el cuerpo.
    }

    public Mono<ServerResponse> listCapabilities(ServerRequest request) { // Atiende el GET de listado de capacidades.
        int page = parseIntegerQueryParam(request, "page", 0); // Obtiene la pagina o usa 0 por defecto.
        int size = parseIntegerQueryParam(request, "size", 10); // Obtiene el tamaño o usa 10 por defecto.
        String sortBy = request.queryParam("sortBy").orElse("name"); // Obtiene el campo de ordenamiento o usa name.
        String direction = request.queryParam("direction").orElse("asc"); // Obtiene la direccion o usa asc.

        return listCapabilitiesUseCase.listCapabilities(page, size, sortBy, direction) // Ejecuta el caso de uso de listado.
                .flatMap(response -> ServerResponse.ok() // Construye una respuesta HTTP 200.
                        .contentType(MediaType.APPLICATION_JSON) // Marca la respuesta como JSON.
                        .bodyValue(response)); // Inserta la pagina en el cuerpo.
    }

    private int parseIntegerQueryParam(ServerRequest request, String paramName, int defaultValue) { // Convierte un query param a entero.
        String rawValue = request.queryParam(paramName).orElse(String.valueOf(defaultValue)); // Usa el valor recibido o un valor por defecto.
        try { // Intenta convertir el texto a entero.
            return Integer.parseInt(rawValue); // Devuelve el entero parseado si es valido.
        } catch (NumberFormatException exception) { // Captura el fallo de conversion numerica.
            throw new ValidationException("Query param '" + paramName + "' must be numeric"); // Propaga un error de validacion entendible.
        }
    }
}
