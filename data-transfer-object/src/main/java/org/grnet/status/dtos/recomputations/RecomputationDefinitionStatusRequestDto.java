package org.grnet.status.dtos.recomputations;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.grnet.status.enums.RecomputationDefinitionStatus;

@Getter
@Setter
public class RecomputationDefinitionStatusRequestDto {

    @NotNull(message = "Status is required.")
    private RecomputationDefinitionStatus status;
}