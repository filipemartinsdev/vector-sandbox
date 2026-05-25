package com.vector_sandbox.application.dto;

import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description
) {
}
