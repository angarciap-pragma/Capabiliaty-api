package com.onclass.capability.infrastructure.config;

import com.onclass.capability.application.mapper.CapabilityPageMapper;
import com.onclass.capability.application.service.CreateCapabilityService;
import com.onclass.capability.application.service.DeleteCapabilityService;
import com.onclass.capability.application.service.ListCapabilitiesService;
import com.onclass.capability.domain.port.CapabilityRepositoryPort;
import com.onclass.capability.domain.port.TechnologyCommandPort;
import com.onclass.capability.domain.port.TechnologyQueryPort;
import com.onclass.capability.domain.usecase.CreateCapabilityUseCase;
import com.onclass.capability.domain.usecase.DeleteCapabilityUseCase;
import com.onclass.capability.domain.usecase.ListCapabilitiesUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;

/**
 * Declara los beans necesarios para ensamblar los casos de uso del microservicio.
 */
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

    @Bean
    public DeleteCapabilityUseCase deleteCapabilityUseCase(
            CapabilityRepositoryPort capabilityRepositoryPort,
            TechnologyCommandPort technologyCommandPort,
            TransactionalOperator transactionalOperator
    ) {
        return new DeleteCapabilityService(capabilityRepositoryPort, technologyCommandPort, transactionalOperator);
    }

    @Bean
    public TransactionalOperator transactionalOperator(ReactiveTransactionManager transactionManager) {
        return TransactionalOperator.create(transactionManager);
    }
}
