package org.grnet.status.dtos.recomputation.definitions;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Getter
@Setter
@Schema(description = "Request to link a recomputation definition to an existing recomputation request")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class LinkRecomputationDefinitionRequest {

    @NotBlank
    @Schema(
            description = "ID of the recomputation request to link",
            example = "cb916570-d4f5-40fb-99c1-85a0f904f8fd"
    )
    private String recomputationRequestId;
}