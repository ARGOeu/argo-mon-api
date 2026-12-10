package org.grnet.status.dtos.recomputations;
public record RecomputationDefinitionElement(
        String metric,
        String hostname,
        String service,
        String group
) {}
