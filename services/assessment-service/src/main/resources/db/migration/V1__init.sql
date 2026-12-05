CREATE TABLE questions (
    id         UUID PRIMARY KEY,
    author_id  UUID         NOT NULL,            -- référence logique vers identity-service
    category   VARCHAR(100) NOT NULL,
    difficulty SMALLINT     NOT NULL CHECK (difficulty BETWEEN 1 AND 5),
    objective  VARCHAR(255),
    type       VARCHAR(10)  NOT NULL CHECK (type IN ('SINGLE','MULTIPLE','OPEN')),
    statement  TEXT         NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE TABLE choices (
    id          UUID PRIMARY KEY,
    question_id UUID         NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    label       VARCHAR(500) NOT NULL,
    correct     BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE TABLE quizzes (
    id               UUID PRIMARY KEY,
    author_id        UUID         NOT NULL,
    title            VARCHAR(200) NOT NULL,
    duration_minutes INT          NOT NULL CHECK (duration_minutes > 0),
    available_from   TIMESTAMP    NOT NULL,
    available_until  TIMESTAMP    NOT NULL,
    max_attempts     INT          NOT NULL DEFAULT 1 CHECK (max_attempts > 0),
    status           VARCHAR(10)  NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','CLOSED')),
    CHECK (available_until > available_from)
);
CREATE TABLE quiz_questions (
    quiz_id     UUID NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES questions(id),
    position    INT  NOT NULL,
    points      NUMERIC(5,2) NOT NULL DEFAULT 1,
    PRIMARY KEY (quiz_id, question_id)
);
CREATE INDEX idx_questions_category ON questions(category);
CREATE INDEX idx_quizzes_author ON quizzes(author_id);
