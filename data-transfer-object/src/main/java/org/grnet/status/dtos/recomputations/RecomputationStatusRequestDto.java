package org.grnet.status.dtos.recomputations;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.grnet.status.enums.RecomputationStatus;

@Getter
@Setter
public class RecomputationStatusRequestDto {

    @NotNull(message = "Status is required.")
    private RecomputationStatus status;
}