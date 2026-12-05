CREATE TABLE attempts (
    id              UUID PRIMARY KEY,
    quiz_id         UUID        NOT NULL,   -- référence logique vers assessment-service
    student_id      UUID        NOT NULL,   -- référence logique vers identity-service
    attempt_number  INT         NOT NULL,
    status          VARCHAR(12) NOT NULL DEFAULT 'IN_PROGRESS'
                    CHECK (status IN ('IN_PROGRESS','SUBMITTED','CORRECTED')),
    started_at      TIMESTAMP   NOT NULL DEFAULT now(),
    submitted_at    TIMESTAMP,
    score           NUMERIC(6,2),
    idempotency_key VARCHAR(100),
    CONSTRAINT uq_attempt_number UNIQUE (quiz_id, student_id, attempt_number),
    CONSTRAINT uq_idempotency    UNIQUE (idempotency_key)
);
CREATE TABLE answers (
    id                  UUID PRIMARY KEY,
    attempt_id          UUID NOT NULL REFERENCES attempts(id) ON DELETE CASCADE,
    question_id         UUID NOT NULL,
    selected_choice_ids UUID[],
    open_text           TEXT,
    points_awarded      NUMERIC(5,2),
    correction_status   VARCHAR(10) NOT NULL DEFAULT 'PENDING'
                        CHECK (correction_status IN ('PENDING','AUTO','MANUAL')),
    UNIQUE (attempt_id, question_id)
);
CREATE INDEX idx_attempts_student ON attempts(student_id);
