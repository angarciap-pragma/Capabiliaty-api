package com.onclass.capability.infrastructure.input.rest.router;

import com.onclass.capability.infrastructure.input.rest.dto.response.CapabilityResponse;
import com.onclass.capability.infrastructure.input.rest.dto.response.ErrorResponse;
import com.onclass.capability.infrastructure.input.rest.handler.CapabilityHandler;
import com.onclass.capability.infrastructure.input.rest.routes.CapabilityRoutes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

/**
 * Configura las rutas funcionales y la documentacion OpenAPI del microservicio de capacidades.
 */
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
                            requestBody = @RequestBody(
                                    required = true,
                                    description = "Payload to create a capability",
                                    content = @Content(schema = @Schema(
                                            implementation = com.onclass.capability.infrastructure.input.rest.dto.request.CreateCapabilityRequest.class
                                    ))
                            ),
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
                                            description = "Capability page returned",
                                            content = @Content(schema = @Schema(
                                                    implementation = com.onclass.capability.domain.model.CapabilityPage.class
                                            ))
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid query params",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = CapabilityRoutes.BASE_PATH + "/{id}",
                    method = RequestMethod.DELETE,
                    operation = @Operation(
                            operationId = "deleteCapabilityById",
                            summary = "Delete capability by id",
                            description = "Deletes a capability and its orphan technologies when they are no longer referenced",
                            parameters = {
                                    @Parameter(name = "id", description = "Capability id")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Capability deleted"),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid id",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Capability not found",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> capabilityRoutes(CapabilityHandler capabilityHandler) {
        return RouterFunctions
                .route(POST(CapabilityRoutes.BASE_PATH), capabilityHandler::createCapability)
                .andRoute(GET(CapabilityRoutes.BASE_PATH), capabilityHandler::listCapabilities)
                .andRoute(DELETE(CapabilityRoutes.BASE_PATH + "/{id}"), capabilityHandler::deleteCapabilityById);
    }
}
