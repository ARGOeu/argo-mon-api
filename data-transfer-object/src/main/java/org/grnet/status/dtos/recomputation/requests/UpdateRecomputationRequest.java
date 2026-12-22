
package org.grnet.status.dtos.recomputation.requests;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.dtos.RecomputationRequestAttachmentDto;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Request to update an existing recomputation issue report")
public class UpdateRecomputationRequest {
 @NotBlank(message = "Requester's name must be defined")
    @Schema(
            description = "Name of the person submitting the update",
            example = "John Doe"
    )
    private String requesterName;

    @NotBlank(message = "Requester's email must be defined")
    @Email
    @Schema(
            description = "Email address of the person submitting the update",
            example = "john.doe@example.com"
    )
    private String requesterEmail;

    @NotBlank
    @Schema(
            description = "Description of the recomputation issue",
            example = "The recomputation for the ENES report is missing results for several endpoints."
    )
    private String description;

    @NotNull(message = "Start of period must be defined")
    @Schema(
            description = "Start of the affected reporting period",
            type = SchemaType.STRING,
            example = "2026-12-01T00:00:00Z"
    )
    private Instant periodStart;

    @NotNull(message = "End of period must be defined")
    @Schema(
            description = "End of the affected reporting period",
            type = SchemaType.STRING,
            example = "2026-12-07T23:59:59Z"
    )
    private Instant periodEnd;

    @Schema(
            description = "IDs of the reports affected by the issue",
            example = "[\"c7a6b0d4-4885-46da-9dd1-1f91d0e9142e\", \"cf010255-cda3-49d8-92d1-926c2c6cf9eb\"]"
    )
    private List<String> reportIds;

    @Valid
    @Schema(
            description = "Services and optional hostnames affected by the issue"
    )
    private List<RecomputationRequestAffectedItemsDto> affectedItems;

   @Valid
   @Schema(
           description = "Files and images attached to the recomputation request",
           implementation = RecomputationRequestAttachmentDto.class
   )
   private List<RecomputationRequestAttachmentDto> attachments;
}
