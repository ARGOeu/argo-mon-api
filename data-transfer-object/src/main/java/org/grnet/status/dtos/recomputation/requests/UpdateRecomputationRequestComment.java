package org.grnet.status.dtos.recomputation.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRecomputationRequestComment {

    @NotBlank
    private String comment;
}