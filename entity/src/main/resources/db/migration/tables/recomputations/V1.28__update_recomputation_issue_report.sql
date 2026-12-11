-- ------------------------------------------------
-- Version: V1.28
-- Description: Migration that updates recomputation requests
-- ------------------------------------------------

ALTER TABLE t_Recomputation_Request_Affected_Item
ALTER COLUMN hostname DROP NOT NULL;