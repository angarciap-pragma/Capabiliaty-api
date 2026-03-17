package com.onclass.capability.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onclass.capability.domain.exception.ConflictException;
import com.onclass.capability.domain.exception.ErrorCode;
import com.onclass.capability.domain.exception.NotFoundException;
import com.onclass.capability.domain.exception.ValidationException;
import com.onclass.capability.infrastructure.input.rest.dto.response.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Traduce las excepciones del microservicio a respuestas HTTP consistentes.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status;
        ErrorCode errorCode;
        String message;

        switch (ex) {
            case ValidationException validationException -> {
                status = HttpStatus.BAD_REQUEST;
                errorCode = validationException.getErrorCode();
                message = validationException.getMessage();
            }
            case ConflictException conflictException -> {
                status = HttpStatus.CONFLICT;
                errorCode = conflictException.getErrorCode();
                message = conflictException.getMessage();
            }
            case NotFoundException notFoundException -> {
                status = HttpStatus.NOT_FOUND;
                errorCode = notFoundException.getErrorCode();
                message = notFoundException.getMessage();
            }
            default -> {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                errorCode = ErrorCode.INTERNAL_ERROR;
                message = "Unexpected server error";
            }
        }

        log.warn("Error on path='{}': {}", exchange.getRequest().getPath().value(), message);

        ErrorResponse errorResponse = new ErrorResponse(
                Instant.now(),
                status.value(),
                errorCode.name(),
                message,
                exchange.getRequest().getPath().value()
        );

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        return Mono.fromCallable(() -> objectMapper.writeValueAsBytes(errorResponse)) // Serializa el DTO de error a bytes.
                .map(bytes -> exchange.getResponse().bufferFactory().wrap(bytes)) // Envuelve los bytes en un buffer reactivo.
                .flatMap(buffer -> exchange.getResponse().writeWith(Mono.just(buffer))) // Escribe el buffer en la respuesta HTTP.
                .onErrorResume(error -> { // Maneja fallos durante la serializacion o escritura.
                    log.error("Error serializing error response", error); // Registra el problema tecnico en logs.
                    return exchange.getResponse().setComplete(); // Cierra la respuesta aunque falle la serializacion.
                });
    }
}
