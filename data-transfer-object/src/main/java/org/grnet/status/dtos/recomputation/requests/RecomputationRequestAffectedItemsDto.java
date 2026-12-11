package org.grnet.status.dtos.recomputation.requests;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Getter
@Setter
@Schema(description = "Service and optional hostname affected by the recomputation issue")
public class RecomputationRequestAffectedItemsDto {

    @Schema(
            description = "Hostname of the affected endpoint. Optional when only the service is specified.",
            example = "compute01.example.org",
            required = false
    )
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String hostname;

    @NotBlank
    @Schema(
            description = "Service identifier",
            example = "org.openstack.nova",
            required = true
    )
    private String service;
}