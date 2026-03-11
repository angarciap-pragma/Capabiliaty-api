package com.onclass.capability.infrastructure.config; // Agrupa la configuracion tecnica del proyecto.

import io.swagger.v3.oas.annotations.OpenAPIDefinition; // Permite definir metadatos globales del contrato OpenAPI.
import io.swagger.v3.oas.annotations.info.Contact; // Permite declarar informacion de contacto en OpenAPI.
import io.swagger.v3.oas.annotations.info.Info; // Permite declarar informacion basica de la API.
import org.springframework.context.annotation.Configuration; // Marca la clase como configuracion de Spring.

@Configuration // Registra esta clase dentro del contexto Spring.
@OpenAPIDefinition( // Define la informacion global que se mostrara en Swagger.
        info = @Info( // Agrupa los metadatos descriptivos de la API.
                title = "Capability API", // Nombre publicado del servicio.
                version = "1.0.0", // Version expuesta del contrato.
                description = "Reactive microservice for capability registration", // Descripcion funcional breve.
                contact = @Contact(name = "On-Class") // Contacto asociado a la API.
        )
)
public class OpenApiConfig { // Clase de configuracion solo documental.
}
