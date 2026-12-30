-- 1. Visit table
CREATE TABLE visits (
                        visit_id UUID PRIMARY KEY,
                        store_id VARCHAR(50) NOT NULL,
                        rep_id VARCHAR(50) NOT NULL,
                        captured_at TIMESTAMPTZ NOT NULL,
                        received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        analysis_status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
                        analysis_score NUMERIC(5,2),
                        request_hash VARCHAR NOT NULL

                        CONSTRAINT chk_analysis_status
                            CHECK (analysis_status IN ('RECEIVED', 'PROCESSING','ANALYSED'))
);

-- 2. Photo table
CREATE TABLE photos (
                        id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        visit_id UUID NOT NULL,
                        photo_id VARCHAR(100) NOT NULL,
                        size_bytes BIGINT NOT NULL,
                        sha256 VARCHAR(64) NOT NULL,

                        CONSTRAINT fk_photo_visit
                            FOREIGN KEY (visit_id)
                                REFERENCES visits(visit_id)
                                ON DELETE CASCADE,

                        CONSTRAINT uq_visit_photo
                            UNIQUE (visit_id, photo_id),

                        CONSTRAINT chk_photo_size
                            CHECK (size_bytes >= 0)
);

-- 3. Answer table
CREATE TABLE answers (
                         id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         visit_id UUID NOT NULL,
                         question_id VARCHAR(50) NOT NULL,
                         value TEXT NOT NULL,

                         CONSTRAINT fk_answer_visit
                             FOREIGN KEY (visit_id)
                                 REFERENCES visits(visit_id)
                                 ON DELETE CASCADE,

                         CONSTRAINT uq_visit_question
                             UNIQUE (visit_id, question_id)
);

-- Indexes for reports and background processing
CREATE INDEX idx_visits_store_captured
    ON visits(store_id, captured_at);

CREATE INDEX idx_visits_captured
    ON visits(captured_at);

CREATE INDEX idx_visits_analysis_status
    ON visits(analysis_status, received_at);

CREATE INDEX idx_answers_question_value
    ON answers(question_id, value);