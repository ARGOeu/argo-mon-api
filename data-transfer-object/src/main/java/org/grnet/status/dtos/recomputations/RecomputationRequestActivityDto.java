
package org.grnet.status.dtos.recomputations;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.enums.RecomputationRequestStatus;

import java.time.Instant;

@Getter
@Setter
@Schema(description = "Activity record describing a status change in a recomputation issue report")
public class RecomputationRequestActivityDto {

    @Schema(
            type = SchemaType.STRING,
            description = "Previous status of the issue report. Null for the initial activity.",
            example = "SUBMITTED"
    )
    @JsonProperty("previous_status")

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public RecomputationRequestStatus previousStatus;

    @Schema(
            type = SchemaType.STRING,
            description = "New status of the issue report",
            example = "APPROVED"
    )
    @JsonProperty("new_status")
    public RecomputationRequestStatus newStatus;

    @Schema(
            type = SchemaType.STRING,
            description = "Username or email of the person who changed the status",
            example = "admin@example.com"
    )
    @JsonProperty("changed_by")
    public String changedBy;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Timestamp when the status change occurred",
            example = "2026-12-10T10:30:00Z"
    )
    @JsonProperty("created_at")
    public Instant createdAt;
}
