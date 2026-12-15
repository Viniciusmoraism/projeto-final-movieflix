CREATE SCHEMA IF NOT EXISTS dw;

CREATE TABLE IF NOT EXISTS dw.filmes (
    id BIGINT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    genero VARCHAR(120) NOT NULL,
    ano INTEGER NOT NULL CHECK (ano >= 1888)
);

CREATE TABLE IF NOT EXISTS dw.usuarios (
    id BIGINT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    idade INTEGER NOT NULL CHECK (idade >= 0),
    pais VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS dw.avaliacoes (
    id BIGINT PRIMARY KEY,
    filme_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    nota INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
    data_avaliacao DATE NOT NULL,
    CONSTRAINT fk_dw_avaliacoes_filme
        FOREIGN KEY (filme_id)
        REFERENCES dw.filmes (id),
    CONSTRAINT fk_dw_avaliacoes_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES dw.usuarios (id)
);

CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_filme_id ON dw.avaliacoes(filme_id);
CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_usuario_id ON dw.avaliacoes(usuario_id);
CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_data ON dw.avaliacoes(data_avaliacao);
