package org.grnet.status.dtos.recomputation.requests;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RecomputationRequestAttachmentResponse {

    private String id;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private String uploadedBy;
    private Instant uploadedAt;
    private String url;

}
