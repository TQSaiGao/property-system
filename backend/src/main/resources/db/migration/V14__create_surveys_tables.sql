-- Create surveys table (问卷/投票主体)
CREATE TABLE surveys (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    type        VARCHAR(20)  NOT NULL DEFAULT 'VOTE',   -- VOTE / SURVEY
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / CLOSED
    end_at      TIMESTAMP,
    created_by  BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE surveys IS '问卷/投票主体';
COMMENT ON COLUMN surveys.type IS 'VOTE=投票, SURVEY=问卷';
COMMENT ON COLUMN surveys.status IS 'ACTIVE=进行中, CLOSED=已关闭';

-- Create survey_options table (选项)
CREATE TABLE survey_options (
    id         BIGSERIAL PRIMARY KEY,
    survey_id  BIGINT NOT NULL REFERENCES surveys(id) ON DELETE CASCADE,
    content    VARCHAR(500) NOT NULL,
    sort_order SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_survey_options_survey_id ON survey_options(survey_id);

COMMENT ON TABLE survey_options IS '投票/问卷选项';

-- Create survey_responses table (业主投票记录)
CREATE TABLE survey_responses (
    id         BIGSERIAL PRIMARY KEY,
    survey_id  BIGINT NOT NULL REFERENCES surveys(id) ON DELETE CASCADE,
    option_id  BIGINT NOT NULL REFERENCES survey_options(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (survey_id, user_id)
);

CREATE INDEX idx_survey_responses_survey_id ON survey_responses(survey_id);
CREATE INDEX idx_survey_responses_user_id ON survey_responses(user_id);

COMMENT ON TABLE survey_responses IS '业主投票记录，每人每卷只能投一次';
