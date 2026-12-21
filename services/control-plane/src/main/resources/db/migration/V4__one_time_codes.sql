DROP TABLE email_verification_tokens;
DROP TABLE password_reset_tokens;

CREATE TABLE one_time_codes
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    purpose    VARCHAR(30) NOT NULL,
    code_hash  VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    attempts   SMALLINT    NOT NULL DEFAULT 0,
    used_at    TIMESTAMPTZ,
    CONSTRAINT ck_one_time_codes_purpose CHECK (purpose IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET')),
    CONSTRAINT ck_one_time_codes_attempts CHECK (attempts >= 0)
);
CREATE INDEX ix_one_time_codes_lookup ON one_time_codes (user_id, purpose, created_at DESC);
CREATE INDEX ix_one_time_codes_expires ON one_time_codes (expires_at);

GRANT SELECT, INSERT, UPDATE, DELETE ON one_time_codes TO aether_app;
