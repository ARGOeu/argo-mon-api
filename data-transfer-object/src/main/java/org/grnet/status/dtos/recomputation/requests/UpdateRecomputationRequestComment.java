package org.grnet.status.dtos.recomputation.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.grnet.status.dtos.RecomputationRequestAttachmentDto;

import java.util.List;

@Getter
@Setter
public class UpdateRecomputationRequestComment {

    @NotBlank
    private String comment;

    @Valid
    private List<RecomputationRequestAttachmentDto> attachments;

}