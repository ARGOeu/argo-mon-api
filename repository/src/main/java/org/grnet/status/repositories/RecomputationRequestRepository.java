package org.grnet.status.repositories;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.commons.lang3.StringUtils;
import org.grnet.status.entities.Page;
import org.grnet.status.entities.PageQuery;
import org.grnet.status.entities.PageQueryImpl;
import org.grnet.status.entities.RecomputationRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Repository responsible for managing RecomputationRequest entities.
 */
@ApplicationScoped
public class RecomputationRequestRepository implements Repository<RecomputationRequest, String> {
    public RecomputationRequest findByIdAndTenantId(String reportId, String tenantId) {
        return find("id = ?1 and tenantId = ?2", reportId, tenantId).firstResult();
    }

    //    public PageQuery<RecomputationIssueReport> findByTenantPageAndSize(
//            int page,
//            int size,
//            String tenantId) {
//
//        var panache = find(
//                "tenantId = ?1 order by createdAt DESC",
//                tenantId
//        ).page(page, size);
//
//        var pageable = new PageQueryImpl<RecomputationIssueReport>();
//        pageable.list = panache.list();
//        pageable.index = page;
//        pageable.size = size;
//        pageable.count = panache.count();
//        pageable.page = Page.of(page, size);
//
//        return pageable;
//    }
    public PageQuery<RecomputationRequest> findByTenantPageAndSize(
            int page,
            int size,
            String tenantId,
            Instant periodStart,
            Instant periodEnd,
            String search,
            String sort,
            String order) {

        var joiner = new StringJoiner(StringUtils.SPACE);
        joiner.add("from RecomputationRequest r");
        joiner.add("where r.tenantId = :tenantId");

        var map = new HashMap<String, Object>();
        map.put("tenantId", tenantId);

        if (periodStart != null && periodEnd != null) {
            joiner.add("and r.periodStart <= :periodEnd");
            joiner.add("and r.periodEnd >= :periodStart");

            map.put("periodStart", periodStart);
            map.put("periodEnd", periodEnd);
        }

        if (StringUtils.isNotBlank(search)) {
            joiner.add("""
                and (
                    lower(r.requesterName) like :search
                    or lower(r.requesterEmail) like :search
                    or lower(r.createdBy) like :search
                    or lower(r.status) like :search
                    or exists (
                        select ai
                        from r.affectedItems ai
                        where lower(ai.service) like :search
                           or lower(ai.hostname) like :search
                    )
                )
                """);

            map.put("search", "%" + search.toLowerCase() + "%");
        }

        var sortFields = Map.of(
                "createdAt", "r.createdAt",
                "requesterName", "r.requesterName",
                "requesterEmail", "r.requesterEmail",
                "periodStart", "r.periodStart",
                "periodEnd", "r.periodEnd",
                "status", "r.status"
        );

        var sortField = sortFields.getOrDefault(sort, "r.createdAt");
        var sortOrder = "asc".equalsIgnoreCase(order) ? "ASC" : "DESC";

        joiner.add("order by " + sortField + " " + sortOrder);

        var query = find(joiner.toString(), map);
        var panache = query.page(page, size);

        var pageable = new PageQueryImpl<RecomputationRequest>();
        pageable.list = panache.list();
        pageable.index = page;
        pageable.size = size;
        pageable.count = query.count();
        pageable.page = Page.of(page, size);

        return pageable;
    }
//
//    public RecomputationRequest findByDefinitionId(String definitionId) {
//        return getEntityManager()
//                .createQuery("""
//                SELECT r
//                FROM RecomputationRequest r
//                JOIN r.recomputationDefinitionIds d
//                WHERE d = :definitionId
//                """, RecomputationRequest.class)
//                .setParameter("definitionId", definitionId)
//                .getResultStream()
//                .findFirst()
//                .orElse(null);
//    }
}

