package org.grnet.status.dtos.recomputation.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRecomputationRequestComment {

    @NotBlank
    private String comment;
}
