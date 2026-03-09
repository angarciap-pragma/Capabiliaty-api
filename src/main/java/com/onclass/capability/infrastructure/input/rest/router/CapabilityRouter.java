package com.onclass.capability.infrastructure.input.rest.router;

import com.onclass.capability.infrastructure.input.rest.handler.CapabilityHandler;
import com.onclass.capability.infrastructure.input.rest.routes.CapabilityRoutes;
import com.onclass.capability.infrastructure.input.rest.dto.response.ErrorResponse;
import com.onclass.capability.infrastructure.input.rest.dto.response.CapabilityResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

// Configura rutas funcionales WebFlux del modulo de capacidades.
@Configuration
public class CapabilityRouter {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = CapabilityRoutes.BASE_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createCapability",
                            summary = "Register capability",
                            description = "Registers a capability and its associated technologies",
                            responses = {
                                    @ApiResponse(
                                            responseCode = "201",
                                            description = "Capability created",
                                            content = @Content(schema = @Schema(implementation = CapabilityResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid payload",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "Capability name already exists",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = CapabilityRoutes.BASE_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listCapabilities",
                            summary = "List capabilities",
                            description = "Lists capabilities with pagination and ordering by name or technology count",
                            parameters = {
                                    @Parameter(name = "page", description = "Page index (starts at 0)"),
                                    @Parameter(name = "size", description = "Page size"),
                                    @Parameter(name = "sortBy", description = "name or technologyCount"),
                                    @Parameter(name = "direction", description = "asc or desc")
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Capability page returned"
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid query params",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> capabilityRoutes(CapabilityHandler capabilityHandler) {
        return RouterFunctions
                .route(POST(CapabilityRoutes.BASE_PATH),
                        capabilityHandler::createCapability)
                .andRoute(GET(CapabilityRoutes.BASE_PATH),
                        capabilityHandler::listCapabilities);
    }
}
