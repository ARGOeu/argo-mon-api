package org.grnet.status.dtos.argo.web.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

public class ArgoRecomputationDefinitionResponse<T> {

   // private ArgoWebApiStatusDto status;

    private T data;
}
