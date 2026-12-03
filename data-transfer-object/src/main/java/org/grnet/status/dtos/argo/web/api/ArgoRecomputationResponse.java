package org.grnet.status.dtos.argo.web.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

public class ArgoRecomputationResponse<T> {

   // private ArgoWebApiStatusDto status;

    private T data;
}
