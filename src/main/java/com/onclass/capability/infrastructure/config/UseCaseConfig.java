package com.onclass.capability.infrastructure.config;

import com.onclass.capability.application.mapper.CapabilityPageMapper;
import com.onclass.capability.application.service.CreateCapabilityService;
import com.onclass.capability.application.service.ListCapabilitiesService;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig { // Conecta interfaces del dominio con sus implementaciones concretas.

    @Bean
    public CreateCapabilityUseCase capabilityServicePort(CapabilityRepositoryPort capabilityRepositoryPort) {
        return new CreateCapabilityService(capabilityRepositoryPort);
    }

    @Bean
    public ListCapabilitiesUseCase listCapabilitiesUseCase(
            CapabilityRepositoryPort capabilityRepositoryPort,
            TechnologyQueryPort technologyQueryPort,
            CapabilityPageMapper capabilityPageMapper
    ) {
        return new ListCapabilitiesService(capabilityRepositoryPort, technologyQueryPort, capabilityPageMapper);
    }
}
