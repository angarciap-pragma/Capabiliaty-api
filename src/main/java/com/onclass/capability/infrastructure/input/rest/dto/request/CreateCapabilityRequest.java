package com.onclass.capability.infrastructure.input.rest.dto.request; // Agrupa los DTO de entrada HTTP.

import java.util.List; // Permite modelar la lista de ids de tecnologias.

public record CreateCapabilityRequest( // Representa el payload recibido para crear una capacidad.
        String name, // Nombre enviado por el cliente.
        String description, // Descripcion enviada por el cliente.
        List<Long> technologyIds // Ids de tecnologias asociadas enviados por el cliente.
) {}
