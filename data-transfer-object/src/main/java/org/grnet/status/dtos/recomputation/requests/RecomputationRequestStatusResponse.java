package org.grnet.status.dtos.recomputation.requests;

import org.grnet.status.enums.RecomputationRequestStatus;

import java.time.Instant;

public record RecomputationRequestStatusResponse(
        String requestId,
        RecomputationRequestStatus status,
        Instant updatedAt
) {}
