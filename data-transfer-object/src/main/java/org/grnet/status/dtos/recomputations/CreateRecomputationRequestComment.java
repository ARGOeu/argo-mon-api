package org.grnet.status.dtos.recomputations;

import jakarta.validation.constraints.NotBlank;

public record CreateRecomputationRequestComment(
        @NotBlank
        String content
) {}
