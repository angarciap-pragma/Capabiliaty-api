package com.onclass.capability.infrastructure.config;

import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import com.onclass.capability.application.service.CreateCapabilityService;
import com.onclass.capability.application.service.ListCapabilitiesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Declara beans necesarios para armar el caso de uso en tiempo de ejecucion.
@Configuration
public class UseCaseConfig {

    // Expone el servicio de dominio con su puerto de persistencia conectado.
    @Bean
    public CreateCapabilityUseCase capabilityServicePort(CapabilityRepositoryPort capabilityRepositoryPort) {
        // Retorna una instancia del caso de uso principal.
        return new CreateCapabilityService(capabilityRepositoryPort);
    }

    @Bean
    public ListCapabilitiesUseCase listCapabilitiesUseCase(
            CapabilityRepositoryPort capabilityRepositoryPort,
            TechnologyQueryPort technologyQueryPort
    ) {
        return new ListCapabilitiesService(capabilityRepositoryPort, technologyQueryPort);
    }
}
