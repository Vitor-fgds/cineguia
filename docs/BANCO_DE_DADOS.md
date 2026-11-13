# Banco de dados do CineGuia

> Referência rápida do modelo. Os scripts em `docs/banco/` foram testados no PostgreSQL
> e são a fonte das migrations do Flyway (Fase 1).

## Diagrama

```mermaid
erDiagram
    CLASSIFICACAO ||--o{ FILME : "classifica"
    FILME ||--|{ FILME_GENERO : "tem"
    GENERO ||--o{ FILME_GENERO : "agrupa"
    FILME ||--o{ AVALIACAO : "recebe"
    ADMINISTRADOR ||--o{ AVALIACAO : "dá"

    CLASSIFICACAO {
        int id PK
        varchar(40) nome UK
        varchar(120) descricao
    }
    GENERO {
        int id PK
        varchar(60) nome UK
    }
    FILME {
        int id PK
        varchar(150) titulo
        text sinopse
        varchar(500) imagem_url
        varchar(500) link_streaming
        varchar(50) plataforma
        smallint ano_lancamento
        smallint duracao_min
        int classificacao_id FK
        timestamptz criado_em
        timestamptz atualizado_em
    }
    FILME_GENERO {
        int filme_id PK, FK
        int genero_id PK, FK
    }
    ADMINISTRADOR {
        int id PK
        varchar(100) nome
        varchar(150) email UK
        varchar(100) senha_hash
        timestamptz criado_em
    }
    AVALIACAO {
        int id PK
        int filme_id FK
        int administrador_id FK
        numeric nota
        timestamptz criado_em
        timestamptz atualizado_em
    }
```

## Tabelas

| Tabela | Para que serve | Regras garantidas no banco |
|---|---|---|
| `classificacao` | Faixa indicativa: Livre, 10, 12, 14, 16 e 18 anos | Nome único sem diferenciar maiúsculas |
| `genero` | Drama, Comédia, Terror... | Nome único sem diferenciar maiúsculas |
| `filme` | O catálogo | RN03 (campos `NOT NULL`), RN04 (`ck_filme_link_http`), RN05 (`uq_filme_titulo_ano`, ignora maiúsculas e acentos) |
| `filme_genero` | Ligação N:N filme × gênero | RN06: `ON DELETE RESTRICT` em `genero_id` |
| `administrador` | Quem entra na área restrita | E-mail único; senha só como hash BCrypt (RN08) |
| `avaliacao` | Nota de 0 a 10 dada por um administrador (RF20) | Uma avaliação por administrador e filme |
| `vw_filme_nota` | Visão com a nota média de cada filme | Apoio para relatórios e para o psql |

RN02 (ao menos um gênero) e RN07 (confirmação) ficam na aplicação: o banco não expressa
"pelo menos um filho" de forma simples, e confirmação é assunto da interface.

## Por que a nota está numa tabela separada

A planilha de recursos tecnológicos sugere o RF20: a nota vem de **avaliações** feitas por
administradores, e o catálogo mostra a **média**. No backend, a entidade `Filme` lê a média
com `@Formula("(select round(avg(a.nota), 1) from avaliacao a where a.filme_id = id)")`,
o que permite ordenar por nota (RF06) sem guardar valor duplicado. No formulário de filme, o
campo "Nota (0 a 10)" grava a avaliação do administrador logado.

## Arquivos

| Arquivo | Vira | Quando roda |
|---|---|---|
| `docs/banco/01_schema.sql` | `V1__schema.sql` | Sempre (Flyway) |
| `docs/banco/02_dados_referencia.sql` | `V2__dados_referencia.sql` | Sempre (Flyway) |
| `docs/banco/filmes-demo.json` | `backend/src/main/resources/seed/filmes-demo.json` | Só com `CINEGUIA_SEED_DEMO=true`, se o catálogo estiver vazio |
| `docs/banco/03_demo.sql` | Não vira migration | Estudo no psql (mesmos filmes do JSON) |

Migration aplicada nunca é editada: qualquer mudança vira `V3__...`, `V4__...`.

## Testar os scripts no psql

Com o banco do Docker no ar (Fase 1 em diante):

```bash
docker compose exec -T db psql -U cineguia -d postgres -c "CREATE DATABASE estudo"
for f in 01_schema 02_dados_referencia 03_demo; do
  docker compose exec -T db psql -U cineguia -d estudo -v ON_ERROR_STOP=1 < docs/banco/$f.sql
done
docker compose exec db psql -U cineguia -d estudo -c "SELECT * FROM vw_filme_nota ORDER BY nota_media DESC;"
```

Você deve ver os 10 filmes de demonstração com a nota média.
