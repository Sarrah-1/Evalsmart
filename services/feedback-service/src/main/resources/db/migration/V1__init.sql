CREATE TABLE resources (
    id         UUID PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    url        VARCHAR(500) NOT NULL,
    competency VARCHAR(100)
);
CREATE TABLE rubrics (
    id    UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL
);
CREATE TABLE rubric_criteria (
    id         UUID PRIMARY KEY,
    rubric_id  UUID NOT NULL REFERENCES rubrics(id) ON DELETE CASCADE,
    label      VARCHAR(255) NOT NULL,
    max_points NUMERIC(5,2) NOT NULL
);
CREATE TABLE feedbacks (
    id          UUID PRIMARY KEY,
    attempt_id  UUID NOT NULL,              -- référence logique vers submission-service
    question_id UUID NOT NULL,
    comment     TEXT NOT NULL,
    resource_id UUID REFERENCES resources(id),
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_feedbacks_attempt ON feedbacks(attempt_id);
