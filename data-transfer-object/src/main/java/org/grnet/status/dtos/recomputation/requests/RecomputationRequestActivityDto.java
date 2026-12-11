
package org.grnet.status.dtos.recomputation.requests;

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
@Schema(description = "Status change activity of a recomputation issue report")
public class RecomputationRequestActivityDto {

    @Schema(
            description = "Previous status before the change",
            example = "SUBMITTED"
    )
    @JsonProperty("previous_status")
    public RecomputationRequestStatus previousStatus;

    @Schema(
            description = "New status after the change",
            example = "APPROVED"
    )
    @JsonProperty("new_status")
    public RecomputationRequestStatus newStatus;

    @Schema(
            description = "Username or email address of the person who changed the status",
            example = "admin@example.com"
    )
    @JsonProperty("changed_by")
    public String changedBy;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Timestamp when the status was changed",
            example = "2026-12-10T11:30:00Z"
    )
    @JsonProperty("created_at")
    public Instant createdAt;

    @Schema(
            description = "Optional description explaining the status change",
            example = "The issue was reviewed and approved for recomputation."
    )
    @JsonProperty("status_description")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String statusDescription;
}
