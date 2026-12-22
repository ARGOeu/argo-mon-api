package org.grnet.status.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.grnet.status.enums.RecomputationRequestStatus;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "t_Recomputation_Request")
public class RecomputationRequest {

    @Id
    @UuidGenerator
    @Column(length = 255)
    private String id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(
            name = "t_Recomputation_Request_Report",
            joinColumns = @JoinColumn(name = "recomputation_request_id")
    )
    @Column(name = "report_id", nullable = false)
    private List<String> reportIds = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "t_Recomputation_Request_Affected_Item",
            joinColumns = @JoinColumn(name = "recomputation_request_id")
    )
    private List<RecomputationRequestAffectedItems> affectedItems = new ArrayList<>();

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "requester_name", nullable = false)
    private String requesterName;

    @Column(name = "requester_email", nullable = false)
    private String requesterEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecomputationRequestStatus status;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "recomputationRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecomputationRequestComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "recomputationRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecomputationRequestReportActivity> activities = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "t_Recomputation_Request_Definition",
            joinColumns = @JoinColumn(name = "recomputation_request_id")
    )
    @Column(name = "recomputation_definition_id", nullable = false)
    private Set<String> recomputationDefinitionIds = new HashSet<>();

    @OneToMany(
            mappedBy = "recomputationRequest",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<RecomputationRequestAttachment> attachments = new ArrayList<>();
}