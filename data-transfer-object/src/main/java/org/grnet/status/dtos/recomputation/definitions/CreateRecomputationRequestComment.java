package org.grnet.status.dtos.recomputation.definitions;

import jakarta.validation.constraints.NotBlank;

public record CreateRecomputationRequestComment(
        @NotBlank
        String content
) {}
