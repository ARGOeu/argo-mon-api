package org.grnet.status.dtos.recomputation.definitions;

import lombok.Getter;
import lombok.Setter;
import org.grnet.status.dtos.argo.web.api.ArgoRecomputationDefinitionResponse;

@Getter
@Setter
public class RecomputationDefinitionResponse {

    private ArgoRecomputationDefinitionResponse definition;

    private String recomputationRequestId;
}
