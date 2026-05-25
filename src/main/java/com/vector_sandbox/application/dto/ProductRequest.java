package com.vector_sandbox.application.dto;

import jakarta.validation.constraints.NotEmpty;

public record ProductRequest(
        @NotEmpty String name,
        @NotEmpty String description
) {
}
