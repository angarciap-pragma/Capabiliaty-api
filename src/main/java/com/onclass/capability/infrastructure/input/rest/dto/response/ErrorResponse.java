package com.onclass.capability.infrastructure.input.rest.dto.response; // Agrupa los DTO de salida HTTP.

import java.time.Instant; // Permite marcar el momento exacto del error.

public record ErrorResponse( // Representa el formato estandar de error expuesto por la API.
        Instant timestamp, // Fecha y hora en la que se genero el error.
        int status, // Codigo HTTP asociado al error.
        String code, // Codigo funcional del error.
        String message, // Mensaje legible para el cliente.
        String path // Ruta HTTP donde ocurrio el error.
) {
}
