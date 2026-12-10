package org.grnet.status.repositories;

import jakarta.enterprise.context.ApplicationScoped;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.entities.RecomputationRequestComment;
/**
 * Repository responsible for managing RecomputationRequest entities.
 */
@ApplicationScoped
public class RecomputationRequestCommentRepository implements Repository<RecomputationRequestComment, String> {

    public RecomputationRequestComment findComment(String tenantId, String requestId, String commentId) {
        return find("""
            id = ?1
            and recomputationRequest.id = ?2
            and recomputationRequest.tenantId = ?3
            """, commentId, requestId, tenantId).firstResult();
    }


}
