package org.grnet.status.dtos.argo.web.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.grnet.status.dtos.recomputations.CustomInstantDeserializer;
import org.grnet.status.dtos.recomputations.RecomputationHistoryDto;
import org.grnet.status.dtos.recomputations.RecomputationRequestDto;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomputationResponse extends RecomputationRequestDto {

    private String id;

    private String status;

    @JsonProperty("timestamp")
    @JsonDeserialize(using = CustomInstantDeserializer.class)
    private Instant timestamp;

    private List<RecomputationHistoryDto> history;


}
