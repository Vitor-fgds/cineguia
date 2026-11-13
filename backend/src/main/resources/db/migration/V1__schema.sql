-- =====================================================================
-- CineGuia · estrutura do banco (PostgreSQL 17)
-- Fonte da migration backend/src/main/resources/db/migration/V1__schema.sql
-- Modelo: docs/BANCO_DE_DADOS.md (diagrama e dicionário de dados)
-- =====================================================================

-- Busca por título sem diferenciar acentos ("acao" encontra "Ação").
CREATE EXTENSION IF NOT EXISTS unaccent;

-- unaccent() não é IMMUTABLE; este invólucro permite usá-la em índices.
CREATE OR REPLACE FUNCTION f_unaccent(texto text)
  RETURNS text
  LANGUAGE sql IMMUTABLE PARALLEL SAFE STRICT
AS $$ SELECT public.unaccent('public.unaccent'::regdictionary, texto) $$;

-- ---------------------------------------------------------------------
-- Classificação indicativa (Livre, 10 anos, 12 anos...)
-- ---------------------------------------------------------------------
CREATE TABLE classificacao (
  id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nome       VARCHAR(40)  NOT NULL,
  descricao  VARCHAR(120)
);
CREATE UNIQUE INDEX uq_classificacao_nome ON classificacao (lower(nome));

-- ---------------------------------------------------------------------
-- Gênero (Drama, Comédia...)
-- ---------------------------------------------------------------------
CREATE TABLE genero (
  id    INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nome  VARCHAR(60) NOT NULL
);
CREATE UNIQUE INDEX uq_genero_nome ON genero (lower(nome));

-- ---------------------------------------------------------------------
-- Administrador (único perfil com login · RN01, RN08)
-- ---------------------------------------------------------------------
CREATE TABLE administrador (
  id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nome        VARCHAR(100) NOT NULL,
  email       VARCHAR(150) NOT NULL,
  senha_hash  VARCHAR(100) NOT NULL,           -- BCrypt, nunca texto puro
  criado_em   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_administrador_email ON administrador (lower(email));

-- ---------------------------------------------------------------------
-- Filme
-- ---------------------------------------------------------------------
CREATE TABLE filme (
  id                INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  titulo            VARCHAR(150) NOT NULL CHECK (btrim(titulo) <> ''),
  sinopse           TEXT         NOT NULL CHECK (btrim(sinopse) <> ''),
  imagem_url        VARCHAR(500) NOT NULL,
  link_streaming    VARCHAR(500) NOT NULL,
  plataforma        VARCHAR(50),
  ano_lancamento    SMALLINT     NOT NULL CHECK (ano_lancamento BETWEEN 1888 AND 2100),
  duracao_min       SMALLINT              CHECK (duracao_min BETWEEN 1 AND 1000),
  classificacao_id  INTEGER      NOT NULL REFERENCES classificacao (id) ON DELETE RESTRICT,
  criado_em         TIMESTAMPTZ  NOT NULL DEFAULT now(),
  atualizado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
  -- RN04 e proteção contra "javascript:" no href
  CONSTRAINT ck_filme_link_http   CHECK (link_streaming ~* '^https?://[^[:space:]]+\.[^[:space:]]+$'),
  -- Capa: URL http(s) ou caminho servido pela aplicação (/capas/... ou /uploads/...)
  CONSTRAINT ck_filme_imagem_url  CHECK (imagem_url ~* '^(https?://|/)[^[:space:]]+$')
);
-- RN05: não pode haver dois filmes com o mesmo título e ano
CREATE UNIQUE INDEX uq_filme_titulo_ano ON filme (lower(f_unaccent(titulo)), ano_lancamento);
CREATE INDEX ix_filme_classificacao ON filme (classificacao_id);

-- ---------------------------------------------------------------------
-- Filme x Gênero (N:N · RN02: ao menos um gênero, validado no serviço)
-- ---------------------------------------------------------------------
CREATE TABLE filme_genero (
  filme_id   INTEGER NOT NULL REFERENCES filme (id)  ON DELETE CASCADE,
  genero_id  INTEGER NOT NULL REFERENCES genero (id) ON DELETE RESTRICT,  -- RN06
  PRIMARY KEY (filme_id, genero_id)
);
CREATE INDEX ix_filme_genero_genero ON filme_genero (genero_id);

-- ---------------------------------------------------------------------
-- Avaliação (RF20 · nota de 0 a 10 dada por um administrador)
-- A nota exibida no catálogo é a média, calculada por consulta.
-- ---------------------------------------------------------------------
CREATE TABLE avaliacao (
  id                INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  filme_id          INTEGER      NOT NULL REFERENCES filme (id)         ON DELETE CASCADE,
  administrador_id  INTEGER      NOT NULL REFERENCES administrador (id) ON DELETE CASCADE,
  nota              NUMERIC(3,1) NOT NULL CHECK (nota BETWEEN 0 AND 10),
  criado_em         TIMESTAMPTZ  NOT NULL DEFAULT now(),
  atualizado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
  CONSTRAINT uq_avaliacao_filme_admin UNIQUE (filme_id, administrador_id)
);
CREATE INDEX ix_avaliacao_filme ON avaliacao (filme_id);

-- ---------------------------------------------------------------------
-- Visão de apoio: filme com a nota média (usada em relatórios e no psql)
-- ---------------------------------------------------------------------
CREATE VIEW vw_filme_nota AS
SELECT f.id,
       f.titulo,
       f.ano_lancamento,
       round(avg(a.nota), 1) AS nota_media,
       count(a.id)           AS qtd_avaliacoes
  FROM filme f
  LEFT JOIN avaliacao a ON a.filme_id = f.id
 GROUP BY f.id, f.titulo, f.ano_lancamento;
