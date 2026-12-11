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

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }
}
