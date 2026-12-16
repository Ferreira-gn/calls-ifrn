CREATE EXTENSION IF NOT EXISTS pgcrypto;
ALTER TABLE usuarios ADD COLUMN senha VARCHAR(100);
ALTER TABLE usuarios ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE usuarios SET senha = crypt('Usuario@123', gen_salt('bf')) WHERE senha IS NULL;
ALTER TABLE usuarios ALTER COLUMN senha SET NOT NULL;
INSERT INTO usuarios (nome, email, matricula, tipo, setor_id, senha, ativo)
VALUES ('Administrador', 'admin@ifrn.edu.br', NULL, 'ADMIN', NULL,
        crypt('Admin@123', gen_salt('bf')), TRUE);
