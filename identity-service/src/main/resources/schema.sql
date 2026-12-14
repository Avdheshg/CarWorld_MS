CREATE TABLE IF NOT EXISTS user_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    reset_token_hash CHAR(64),
    reset_expires_at TIMESTAMPTZ,
    password_changed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT user_accounts_email_lowercase CHECK (email = lower(email))
);

CREATE INDEX IF NOT EXISTS idx_user_accounts_reset_token
    ON user_accounts(reset_token_hash)
    WHERE reset_token_hash IS NOT NULL;
