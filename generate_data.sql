BEGIN;

-- Step 1: Generate exactly 100,000 new visits
CREATE TEMP TABLE generated_visit_ids (
                                          visit_id UUID PRIMARY KEY
) ON COMMIT DROP;

WITH new_visits AS (
    INSERT INTO visits (
                        visit_id,
                        store_id,
                        rep_id,
                        captured_at,
                        analysis_status,
                        request_hash
        )
        SELECT
            gen_random_uuid(),
            'STORE' || LPAD((n % 100 + 1)::TEXT, 3, '0'),
            'REP' || LPAD((n % 50 + 1)::TEXT, 3, '0'),
            NOW() - (random() * INTERVAL '30 days'),
            NOW(),
            'RECEIVED',
            REPEAT('a', 64)
        FROM generate_series(1, 100000) AS n
        RETURNING visit_id
)
INSERT INTO generated_visit_ids
SELECT visit_id FROM new_visits;


-- Step 2: Generate 1–3 photos for each visit
INSERT INTO photos (
    visit_id,
    photo_id,
    size_bytes,
    sha256
)
SELECT
    v.visit_id,
    'PHOTO_' || p.photo_number,
    102400 + floor(random() * 900000)::BIGINT,
    REPEAT('b', 64)
FROM generated_visit_ids v
         CROSS JOIN LATERAL generate_series(
        1,
        1 + floor(random() * 3)::INT
                            ) AS p(photo_number);


-- Step 3: Generate Q1 and Q2 answers
INSERT INTO answers (
    visit_id,
    question_id,
    value
)
SELECT
    v.visit_id,
    q.question_id,
    CASE
        WHEN q.question_id = 'Q1'
            AND random() < 0.7 THEN 'yes'
        WHEN q.question_id = 'Q1' THEN 'no'
        ELSE 'Products properly displayed'
        END
FROM generated_visit_ids v
         CROSS JOIN (
    VALUES ('Q1'), ('Q2')
) AS q(question_id);


-- Step 4: Display generated record counts
SELECT
    COUNT(*) AS generated_visits
FROM generated_visit_ids;

SELECT
    COUNT(*) AS generated_photos
FROM photos
WHERE visit_id IN (
    SELECT visit_id FROM generated_visit_ids
);

SELECT
    COUNT(*) AS generated_answers
FROM answers
WHERE visit_id IN (
    SELECT visit_id FROM generated_visit_ids
);

COMMIT;