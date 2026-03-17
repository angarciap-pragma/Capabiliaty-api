package com.onclass.capability.infrastructure.input.rest.dto.request; // Agrupa los DTO de entrada HTTP.

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List; // Permite modelar la lista de ids de tecnologias.

/**
 * Representa el payload HTTP requerido para registrar una capacidad.
 */
public record CreateCapabilityRequest( // Representa el payload recibido para crear una capacidad.
        @NotBlank(message = "Capability name is required")
        @Size(max = 50, message = "Capability name exceeds 50 characters")
        @Schema(description = "Capability name. Business rule: max 50 characters and cannot be blank", example = "Backend")
        String name, // Nombre enviado por el cliente.
        @NotBlank(message = "Capability description is required")
        @Size(max = 90, message = "Capability description exceeds 90 characters")
        @Schema(description = "Capability description. Business rule: max 90 characters and cannot be blank", example = "Backend development profile")
        String description, // Descripcion enviada por el cliente.
        @NotEmpty(message = "Capability technologies are required")
        @Size(min = 3, max = 20, message = "Capability technologies must contain between 3 and 20 ids")
        @Schema(description = "Technology ids associated with the capability", example = "[1,2,3]")
        List<Long> technologyIds // Ids de tecnologias asociadas enviados por el cliente.
) {}
