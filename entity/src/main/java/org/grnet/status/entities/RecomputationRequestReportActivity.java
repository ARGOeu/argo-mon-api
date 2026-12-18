package org.grnet.status.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.grnet.status.enums.RecomputationRequestStatus;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "t_Recomputation_Request_Activity")
public class RecomputationRequestReportActivity {

    @Id
    @UuidGenerator
    @Column(length = 255)
    private String id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recomputation_request_id", nullable = false)
    private RecomputationRequest recomputationRequest;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 50)
    private RecomputationRequestStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 50)
    private RecomputationRequestStatus newStatus;

    @Column(name = "changed_by", nullable = false)
    private String changedBy;

    @Column(name = "status_description", columnDefinition = "TEXT")
    private String statusDescription;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}