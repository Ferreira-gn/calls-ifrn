CREATE UNIQUE INDEX idx_usuarios_email_lower ON usuarios (lower(email));
CREATE UNIQUE INDEX idx_setores_sigla_lower ON setores (lower(sigla));
