CREATE TABLE tokens_revogados (
    token_hash CHAR(64) PRIMARY KEY,
    expira_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_tokens_revogados_expira_em ON tokens_revogados (expira_em);
