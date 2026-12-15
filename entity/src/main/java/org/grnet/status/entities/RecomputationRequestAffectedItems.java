package org.grnet.status.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class RecomputationRequestAffectedItems {

    @Column(name = "hostname", nullable = false)
    private String hostname;

    @Column(name = "service", nullable = false)
    private String service;
}