
package org.grnet.status.dtos.recomputation.definitions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecomputationDefinitionElement {

    private String metric;
    private String hostname;
    private String service;
    private String group;

    public RecomputationDefinitionElement() {
    }

    public RecomputationDefinitionElement(String metric, String hostname, String service, String group) {
        this.metric = metric;
        this.hostname = hostname;
        this.service = service;
        this.group = group;
    }

}