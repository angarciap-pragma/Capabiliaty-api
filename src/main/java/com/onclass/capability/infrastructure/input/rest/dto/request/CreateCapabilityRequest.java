package com.onclass.capability.infrastructure.input.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateCapabilityRequest(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Size(max = 90) String description,
        @NotEmpty @Size(min = 3, max = 20) List<@NotNull Long> technologyIds
) {}
