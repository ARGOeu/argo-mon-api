package org.grnet.status.dtos.recomputations;

import org.grnet.status.enums.RecomputationRequestStatus;

import java.time.Instant;

public record RecomputationRequestHistory(
        RecomputationRequestStatus previousStatus,
        RecomputationRequestStatus newStatus,
        String changedBy,
        String comment,
        Instant changedAt
) {}
