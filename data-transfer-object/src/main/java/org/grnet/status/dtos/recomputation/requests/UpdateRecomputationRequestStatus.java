package org.grnet.status.dtos.recomputation.requests;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.enums.RecomputationRequestStatus;

@Schema(description = "Request to update the status of a recomputation issue report")
public record UpdateRecomputationRequestStatus(

        @NotNull
        @Schema(
                description = "New status of the recomputation request",
                example = "APPROVED",
                required = true
        )
        RecomputationRequestStatus status,

        @Schema(
                description = "Optional comment explaining the status change",
                example = "The request is being investigated."
        )
        String comment
) {}