-- ------------------------------------------------
-- Version: V1.29
-- Description: Migration that updates recomputation request comment
-- ------------------------------------------------
ALTER TABLE t_Recomputation_Request_Comment
    ADD COLUMN updated_by VARCHAR(255) DEFAULT NULL,
    ADD COLUMN updated_at TIMESTAMP DEFAULT NULL;