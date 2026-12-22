-- ------------------------------------------------
-- Version: V1.32
-- Description: Migration that creates recomputation request attachment table
-- ------------------------------------------------
ALTER TABLE t_Recomputation_Request_Attachment

    ALTER COLUMN recomputation_request_id DROP NOT NULL;

ALTER TABLE t_Recomputation_Request_Attachment
    ADD COLUMN comment_id VARCHAR(255);

ALTER TABLE t_Recomputation_Request_Attachment
    ADD CONSTRAINT fk_attachment_comment
    FOREIGN KEY (comment_id)
    REFERENCES t_Recomputation_Request_Comment(id);

ALTER TABLE t_Recomputation_Request_Attachment
    ADD CONSTRAINT chk_attachment_owner
    CHECK (
        (recomputation_request_id IS NOT NULL AND comment_id IS NULL)
        OR
        (recomputation_request_id IS NULL AND comment_id IS NOT NULL)
    );