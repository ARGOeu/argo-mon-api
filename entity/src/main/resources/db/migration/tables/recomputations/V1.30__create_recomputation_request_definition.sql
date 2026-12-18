-- ------------------------------------------------
-- Version: V1.30
-- Description: Migration that creates recomputation request definition table
-- ------------------------------------------------
CREATE TABLE t_Recomputation_Request_Definition (
    recomputation_request_id VARCHAR(255) NOT NULL,
    recomputation_definition_id VARCHAR(255) NOT NULL,

    PRIMARY KEY (recomputation_request_id, recomputation_definition_id),

    CONSTRAINT uq_recomputation_definition
        UNIQUE (recomputation_definition_id),

    CONSTRAINT fk_recomputation_request_definition
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_recomputation_request_definition_request_id
    ON t_Recomputation_Request_Definition (recomputation_request_id);