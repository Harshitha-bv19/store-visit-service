ALTER TABLE visits
    DROP COLUMN received_at;

DROP INDEX IF EXISTS idx_visits_analysis_status;

CREATE INDEX idx_visits_analysis_status
    ON visits(analysis_status);

ALTER TABLE visits
    DROP COLUMN IF EXISTS analysis_score;