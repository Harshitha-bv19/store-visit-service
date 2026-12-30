CREATE TABLE visit_analysis (
                                id BIGSERIAL PRIMARY KEY,
                                visit_id UUID NOT NULL UNIQUE,
                                analysis_status VARCHAR(20) NOT NULL,
                                analysis_message TEXT,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_visit_analysis
                                    FOREIGN KEY (visit_id)
                                        REFERENCES visits(visit_id)
);

DROP INDEX IF EXISTS idx_visits_analysis_status;

ALTER TABLE visits
    DROP COLUMN IF EXISTS analysis_status;