-- Usuários autenticáveis da API (JWT). O hash é BCrypt e as roles são
-- gravadas como nomes simples separados por vírgula (ex.: TRABALHADOR).
CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    username VARCHAR(150) NOT NULL UNIQUE,
    senha_hash VARCHAR(100) NOT NULL,
    roles VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_usuarios_username ON usuarios(username);
