package org.grnet.status.dtos.recomputation.definitions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ArgoRecomputationDefinitionResponse {

    private List<RecomputationDefinitionResponse> data;
}
