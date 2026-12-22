
package org.grnet.status.dtos.recomputation.requests;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.enums.RecomputationRequestStatus;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Schema(description = "Response containing a recomputation issue report")
public class RecomputationRequestResponse {

    @Schema(
            type = SchemaType.STRING,
            implementation = String.class,
            description = "Unique identifier of the recomputation request",
            example = "7cbccbcd-7407-4190-8223-08b1ca2437b5"
    )
    @JsonProperty("id")
    public String id;

    @Schema(
            type = SchemaType.STRING,
            description = "Identifier of the tenant associated with the recomputation request",
            example = "eosc-beyond"
    )
    @JsonProperty("tenant_id")
    public String tenantId;

    @Schema(
            type = SchemaType.STRING,
            description = "Name of the person who submitted the recomputation request",
            example = "John Doe"
    )
    @JsonProperty("requester_name")
    public String requesterName;

    @Schema(
            type = SchemaType.STRING,
            description = "Email address of the requester",
            example = "john.doe@example.com"
    )
    @JsonProperty("requester_email")
    public String requesterEmail;

    @Schema(
            type = SchemaType.STRING,
            description = "Description of the recomputation request",
            example = "Missing results for some endpoints in the ENES report."
    )
    @JsonProperty("description")
    public String description;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Start of the affected reporting period",
            example = "2026-12-01T00:00:00Z"
    )
    @JsonProperty("period_start")
    public Instant periodStart;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "End of the affected reporting period",
            example = "2026-12-07T23:59:59Z"
    )
    @JsonProperty("period_end")
    public Instant periodEnd;

    @Schema(
            type = SchemaType.STRING,
            description = "Current status of the recomputation request",
            example = "SUBMITTED"
    )
    @JsonProperty("status")
    public RecomputationRequestStatus status;

    @Schema(
            type = SchemaType.ARRAY,
            implementation = String.class,
            description = "IDs of the reports affected by the issue",
            example = "[\"c7a6b0d4-4885-46da-9dd1-1f91d0e9142e\", \"cf010255-cda3-49d8-92d1-926c2c6cf9eb\"]"
    )
    @JsonProperty("report_ids")
    public List<String> reportIds;

    @Schema(
            type = SchemaType.ARRAY,
            implementation = RecomputationRequestAffectedItemsDto.class,
            description = "Services and optional hostnames affected by the issue"
    )
    @JsonProperty("affected_items")
    public List<RecomputationRequestAffectedItemsDto> affectedItems;

    @Schema(
            type = SchemaType.ARRAY,
            implementation = RecomputationRequestCommentResponse.class,
            description = "Comments associated with the recomputation request"
    )
    @JsonProperty("comments")
    public List<RecomputationRequestCommentResponse> comments;

    @Schema(
            type = SchemaType.ARRAY,
            implementation = RecomputationRequestActivityDto.class,
            description = "Status change history of the recomputation request"
    )
    @JsonProperty("activities")
    public List<RecomputationRequestActivityDto> activities;

    @Schema(
            type = SchemaType.STRING,
            description = "Username of the person who created the recomputation request",
            example = "john.doe@example.com"
    )
    @JsonProperty("created_by")
    public String createdBy;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Timestamp when the recomputation request was created",
            example = "2026-12-10T10:30:00Z"
    )
    @JsonProperty("created_at")
    public Instant createdAt;

    @Schema(
            type = SchemaType.STRING,
            description = "Username of the person who last updated the recomputation request",
            example = "admin@example.com"
    )
    @JsonProperty("updated_by")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String updatedBy;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Timestamp when the recomputation request was last updated",
            example = "2026-12-10T11:30:00Z"
    )
    @JsonProperty("updated_at")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public Instant updatedAt;

    @Schema(
            type = SchemaType.ARRAY,
            implementation = String.class,
            description = "IDs of recomputation definitions linked to this request"
    )
    @JsonProperty("recomputation_definition_ids")
    public Set<String> recomputationDefinitionIds;
    @Schema(
            type = SchemaType.ARRAY,
            implementation = RecomputationRequestAttachmentResponse.class,
            description = "Images and files attached to the recomputation request"
    )
    @JsonProperty("attachments")
    public List<RecomputationRequestAttachmentResponse> attachments;
}
