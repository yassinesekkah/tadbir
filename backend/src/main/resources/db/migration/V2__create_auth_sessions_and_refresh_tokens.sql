CREATE TABLE auth_sessions (
    id UUID PRIMARY KEY,
    user_account_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    revocation_reason TEXT,
    CONSTRAINT fk_auth_sessions_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_accounts (id) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT ck_auth_sessions_fixed_expiry CHECK (
        isfinite(created_at)
        AND isfinite(expires_at)
        AND expires_at = created_at + INTERVAL '168 hours'
    ),
    CONSTRAINT ck_auth_sessions_revocation CHECK (
        (revoked_at IS NULL AND revocation_reason IS NULL)
        OR (
            revoked_at IS NOT NULL AND isfinite(revoked_at)
            AND revocation_reason IS NOT NULL AND revocation_reason ~ '[^[:space:]]'
        )
    )
);

CREATE INDEX ix_auth_sessions_user_account_id_and_id ON auth_sessions (user_account_id, id);
CREATE INDEX ix_auth_sessions_expires_at ON auth_sessions (expires_at);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL,
    token_hash BYTEA NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    CONSTRAINT fk_refresh_tokens_session
        FOREIGN KEY (session_id) REFERENCES auth_sessions (id) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_refresh_tokens_hash_length CHECK (octet_length(token_hash) = 32),
    CONSTRAINT ck_refresh_tokens_usage CHECK (
        isfinite(issued_at)
        AND (used_at IS NULL OR (isfinite(used_at) AND used_at >= issued_at))
    )
);

CREATE INDEX ix_refresh_tokens_session_id ON refresh_tokens (session_id);

CREATE UNIQUE INDEX uq_refresh_tokens_unused_per_session
    ON refresh_tokens (session_id)
    WHERE used_at IS NULL;
