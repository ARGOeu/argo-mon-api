
package org.grnet.status.dtos.recomputations;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Request to submit a recomputation issue report")
public class CreateRecomputationRequest {

        @Schema(
                description = "Description of the recomputation issue",
                example = "The recomputation for the ENES report is missing results for several endpoints."
        )
        @NotBlank(message = "Request description  can must be defined")
        private String description;

        @Schema(
                description = "IDs of the reports affected by the issue",
                example = "[\"c7a6b0d4-4885-46da-9dd1-1f91d0e9142e\", \"EGI\"]"
        )
        private List<String> reportIds;

        @Valid
        @Schema(
                description = "Services and optional hostnames affected by the issue"
        )
        private List<RecomputationRequestAffectedItemsDto> affectedItems;

        @NotNull(message = "Start date of the request can must be defined")
        @Schema(
                description = "Start of the affected reporting period",
                type = SchemaType.STRING,
                example = "2026-12-01T00:00:00Z"
        )
        private Instant periodStart;

        @NotNull(message = "End date of the request can must be defined")
        @Schema(
                description = "End of the affected reporting period",
                type = SchemaType.STRING,
                example = "2026-12-07T23:59:59Z"
        )
        private Instant periodEnd;

        @NotBlank(message = "Requester's name can must be defined")
        @Schema(
                description = "Name of the person submitting the issue",
                example = "John Doe"
        )
        private String requesterName;

        @NotBlank(message = "Requester's email can must be defined")
        @Email
        @Schema(
                description = "Email address of the person submitting the issue",
                example = "john.doe@example.com"
        )
        private String requesterEmail;
}
