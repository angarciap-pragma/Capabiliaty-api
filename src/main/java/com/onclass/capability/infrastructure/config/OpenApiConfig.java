package com.onclass.capability.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

// Declara metadatos OpenAPI del microservicio.
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Capability API",
                version = "1.0.0",
                description = "Reactive microservice for capability registration",
                contact = @Contact(name = "On-Class")
        )
)
public class OpenApiConfig {
    // Clase de configuracion sin comportamiento adicional.
}

