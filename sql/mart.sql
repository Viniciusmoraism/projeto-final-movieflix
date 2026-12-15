CREATE SCHEMA IF NOT EXISTS mart;

CREATE OR REPLACE VIEW mart.top10_filmes_por_genero AS
WITH base AS (
    SELECT
        f.genero,
        f.id AS filme_id,
        f.titulo,
        COALESCE(AVG(a.nota)::numeric(10,2), 0.00) AS nota_media,
        COUNT(a.id) AS total_avaliacoes
    FROM dw.filmes f
    LEFT JOIN dw.avaliacoes a
        ON a.filme_id = f.id
    GROUP BY f.genero, f.id, f.titulo
), ranked AS (
    SELECT
        b.*,
        ROW_NUMBER() OVER (
            PARTITION BY b.genero
            ORDER BY b.nota_media DESC, b.total_avaliacoes DESC, b.titulo ASC
        ) AS posicao_genero
    FROM base b
)
SELECT
    genero,
    posicao_genero,
    filme_id,
    titulo,
    nota_media,
    total_avaliacoes
FROM ranked
WHERE posicao_genero <= 10
ORDER BY genero, posicao_genero;

CREATE OR REPLACE VIEW mart.nota_media_por_faixa_etaria AS
WITH usuarios_faixa AS (
    SELECT
        u.id,
        CASE
            WHEN u.idade < 18 THEN 'Menor de 18'
            WHEN u.idade BETWEEN 18 AND 24 THEN '18-24'
            WHEN u.idade BETWEEN 25 AND 34 THEN '25-34'
            WHEN u.idade BETWEEN 35 AND 44 THEN '35-44'
            WHEN u.idade BETWEEN 45 AND 54 THEN '45-54'
            ELSE '55+'
        END AS faixa_etaria
    FROM dw.usuarios u
)
SELECT
    uf.faixa_etaria,
    COALESCE(AVG(a.nota)::numeric(10,2), 0.00) AS nota_media,
    COUNT(a.id) AS total_avaliacoes
FROM usuarios_faixa uf
LEFT JOIN dw.avaliacoes a
    ON a.usuario_id = uf.id
GROUP BY uf.faixa_etaria
ORDER BY
    CASE uf.faixa_etaria
        WHEN 'Menor de 18' THEN 1
        WHEN '18-24' THEN 2
        WHEN '25-34' THEN 3
        WHEN '35-44' THEN 4
        WHEN '45-54' THEN 5
        ELSE 6
    END;

CREATE OR REPLACE VIEW mart.quantidade_avaliacoes_por_pais AS
SELECT
    u.pais,
    COUNT(a.id) AS quantidade_avaliacoes
FROM dw.usuarios u
LEFT JOIN dw.avaliacoes a
    ON a.usuario_id = u.id
GROUP BY u.pais
ORDER BY quantidade_avaliacoes DESC, u.pais ASC;

CREATE OR REPLACE VIEW mart.cinco_filmes_mais_populares AS
SELECT
    f.id AS filme_id,
    f.titulo,
    f.genero,
    COUNT(a.id) AS quantidade_avaliacoes,
    COALESCE(AVG(a.nota)::numeric(10,2), 0.00) AS nota_media
FROM dw.filmes f
LEFT JOIN dw.avaliacoes a
    ON a.filme_id = f.id
GROUP BY f.id, f.titulo, f.genero
ORDER BY quantidade_avaliacoes DESC, nota_media DESC, f.titulo ASC
LIMIT 5;

CREATE OR REPLACE VIEW mart.generos_com_melhores_avaliacoes AS
SELECT
    f.genero,
    COALESCE(AVG(a.nota)::numeric(10,2), 0.00) AS nota_media,
    COUNT(a.id) AS total_avaliacoes
FROM dw.filmes f
LEFT JOIN dw.avaliacoes a
    ON a.filme_id = f.id
GROUP BY f.genero
ORDER BY nota_media DESC, total_avaliacoes DESC, f.genero ASC;
