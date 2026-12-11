package org.grnet.status.dtos.recomputation.requests;

import jakarta.validation.constraints.NotBlank;

public record CreateRecomputationRequestComment(
        @NotBlank
        String content
) {}
