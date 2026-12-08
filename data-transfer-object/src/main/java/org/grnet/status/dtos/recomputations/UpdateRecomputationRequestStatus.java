package org.grnet.status.dtos.recomputations;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.enums.RecomputationRequestStatus;

@Schema(description = "Request to update the status of a recomputation issue report")
public record UpdateRecomputationRequestStatus(

        @NotNull
        @Schema(
                description = "New status of the recomputation issue report",
                example = "SUBMITTED",
                required = true
        )
        RecomputationRequestStatus status,

        @Schema(
                description = "Optional comment explaining the status change",
                example = "The issue is being investigated."
        )
        String comment
) {}