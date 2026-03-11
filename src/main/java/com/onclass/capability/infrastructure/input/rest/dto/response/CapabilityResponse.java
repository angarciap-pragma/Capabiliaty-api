package com.onclass.capability.infrastructure.input.rest.dto.response;

import java.util.List;

public record CapabilityResponse(
        Long id,
        String name,
        String description,
        List<Long> technologyIds
) {
}
