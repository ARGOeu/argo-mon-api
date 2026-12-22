-- ------------------------------------------------
-- Version: V1.31
-- Description: Migration that creates recomputation request image table
-- ------------------------------------------------
CREATE TABLE t_Recomputation_Request_Attachment (
    id VARCHAR(255) PRIMARY KEY,
    recomputation_request_id VARCHAR(255) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(255) NOT NULL,
    uploaded_by VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_recomputation_request_attachment
        FOREIGN KEY (recomputation_request_id)
        REFERENCES t_Recomputation_Request(id)
        ON DELETE CASCADE
);