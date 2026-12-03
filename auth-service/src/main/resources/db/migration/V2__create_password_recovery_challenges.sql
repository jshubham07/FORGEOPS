CREATE TABLE password_recovery_challenges
(
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    otp_hash VARCHAR(128) NOT NULL,
    reset_token_hash VARCHAR(128),
    requested_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    resend_after TIMESTAMPTZ NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    verified_at TIMESTAMPTZ,
    consumed_at TIMESTAMPTZ
);

CREATE INDEX idx_password_recovery_latest ON password_recovery_challenges (email, requested_at DESC);
CREATE INDEX idx_password_recovery_unconsumed ON password_recovery_challenges (expires_at) WHERE consumed_at IS NULL;
