
-- ------------------------------------------------
-- Version: V1.27
-- Description: Introduces recomputation issue reports
-- ------------------------------------------------

CREATE TABLE t_Recomputation_Request (
    id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    period_start TIMESTAMP NOT NULL,
    period_end TIMESTAMP NOT NULL,
    requester_name VARCHAR(255) NOT NULL,
    requester_email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'SUBMITTED',
    created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_by VARCHAR(255) DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_recomputation_request_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES t_Tenant (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_tenant_id
    ON t_Recomputation_Request (tenant_id);

CREATE INDEX idx_recomputation_request_status
    ON t_Recomputation_Request (status);

CREATE INDEX idx_recomputation_request_created_at
    ON t_Recomputation_Request (created_at);


-- ------------------------------------------------
-- Recomputation Request Reports
-- ------------------------------------------------

CREATE TABLE t_Recomputation_Request_Report (
    recomputation_request_id VARCHAR(255) NOT NULL,
    report_id VARCHAR(255) NOT NULL,

    PRIMARY KEY (recomputation_request_id, report_id),

    CONSTRAINT fk_recomputation_request_report
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_report_id
    ON t_Recomputation_Request_Report (report_id);


-- ------------------------------------------------
-- Recomputation Request Affected Items
-- ------------------------------------------------

CREATE TABLE t_Recomputation_Request_Affected_Item (
    recomputation_request_id VARCHAR(255) NOT NULL,
    hostname VARCHAR(255) NOT NULL,
    service VARCHAR(255) NOT NULL,

    CONSTRAINT fk_recomputation_request_affected_item
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_affected_item
    ON t_Recomputation_Request_Affected_Item (recomputation_request_id);


-- ------------------------------------------------
-- Recomputation Request Comments
-- ------------------------------------------------

CREATE TABLE t_Recomputation_Request_Comment (
    id VARCHAR(255) NOT NULL,
    recomputation_request_id VARCHAR(255) NOT NULL,
    comment TEXT NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_recomputation_request_comment
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_comment_id
    ON t_Recomputation_Request_Comment (recomputation_request_id);

CREATE INDEX idx_recomputation_request_comment_created_at
    ON t_Recomputation_Request_Comment (created_at);


-- ------------------------------------------------
-- Recomputation Request Activity History
-- ------------------------------------------------

CREATE TABLE t_Recomputation_Request_Activity (
    id VARCHAR(255) NOT NULL,
    recomputation_request_id VARCHAR(255) NOT NULL,
    previous_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    status_description TEXT,

    PRIMARY KEY (id),

    CONSTRAINT fk_recomputation_request_activity
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_activity_id
    ON t_Recomputation_Request_Activity (recomputation_request_id);

CREATE INDEX idx_recomputation_request_activity_created_at
    ON t_Recomputation_Request_Activity (created_at);
