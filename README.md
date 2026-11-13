<p><img src="docs/design/cineguia-logo.svg" alt="CineGuia" width="220"></p>

# CineGuia · guia de desenvolvimento

Ache o filme certo em poucos cliques. Este é o **kit de desenvolvimento** do CineGuia,
o catálogo web de filmes da DJVI Sistemas Web: plano por fases, skills do Claude Code,
estrutura do banco, protótipo das telas e scripts. Ele vive na branch `dev`.

![Java 25](https://img.shields.io/badge/Java-25-11242f?style=flat-square)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-11242f?style=flat-square)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-11242f?style=flat-square)
![React 19](https://img.shields.io/badge/React-19-11242f?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-2%20containers-e3a21a?style=flat-square)
![Railway](https://img.shields.io/badge/Railway-deploy-e3a21a?style=flat-square)

## Sumário

- [O que vamos construir](#o-que-vamos-construir)
- [Comece aqui](#comece-aqui)
- [Rodar em desenvolvimento](#rodar-em-desenvolvimento)
- [As branches](#as-branches)
- [As fases](#as-fases)
- [Skills do Claude Code](#skills-do-claude-code)
- [Capas e links dos filmes](#capas-e-links-dos-filmes)
- [Entrega da versão 1.0](#entrega-da-versão-10)
- [Mapa das pastas](#mapa-das-pastas)

## O que vamos construir

- **Visitante**, sem login: busca por título, filtra por gênero e classificação, ordena,
  lê a sinopse e clica em **Assistir agora**.
- **Administrador**, com login: cadastra, edita e exclui filmes, gêneros e classificações,
  e dá nota aos filmes.
- Visual idêntico ao protótipo aprovado (`docs/prototipo/cineguia-prototipo.html`), com a
  identidade da DJVI, em celular, tablet e computador.
- Roda em qualquer PC com **Docker** (banco + aplicação) e fica publicado na **Railway**.

```mermaid
flowchart LR
  N["Navegador"] --> A["Aplicação Spring Boot<br/>React (telas) + API /api"]
  A --> B[("PostgreSQL 17")]
```

## Comece aqui

1. Abra o `docs/PLANO.md` e siga a **Fase 0**: instalar ferramentas, criar o repositório,
   colocar este kit na branch `dev` e rodar `bash setup-skills.sh`.
2. A cada fase: crie a branch, abra o Claude Code, cole o prompt da fase, revise, teste e
   faça o pull request para a `dev`. A "Rotina de cada fase" está no topo do plano.

| Ferramenta | Versão | Como verificar |
|---|---|---|
| JDK (Eclipse Temurin) | 25 | `java -version` |
| Node.js | 22 LTS (22.12 ou mais novo) | `node -v` |
| Docker Desktop | atual | `docker --version` |
| Git e GitHub CLI | atual | `git --version` · `gh auth status` |
| Claude Code | atual | `claude --version` |

> [!TIP]
> No Windows, rode os scripts `.sh` no **Git Bash**, que vem com o Git.

## Rodar em desenvolvimento

Com o `.env` criado (`cp .env.example .env`, com `JWT_SECRET` preenchido):

```bash
docker compose up -d db                                                  # PostgreSQL em :47432
cd backend && ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev   # API em :47080
cd frontend && npm ci && npm run dev                                     # site em :47173
```

Cada passo tem seu guia: [`backend/README.md`](backend/README.md) e
[`frontend/README.md`](frontend/README.md). Para o sistema completo em Docker, veja
`docs/produto/README.md` (é o README da branch `main`).

## As branches

```mermaid
flowchart LR
  F["fase/NN-nome<br/>trabalho em andamento"] -- "pull request" --> D["dev<br/>código + plano + skills"]
  D -- "scripts/publicar.sh main" --> M["main<br/>só o que roda (Docker)"]
  D -- "scripts/publicar.sh railway" --> R["railway<br/>adaptada à Railway"]
  R -- "deploy automático" --> RW(("Railway"))
```

| Branch | Para quem | O que tem |
|---|---|---|
| `main` | Quem só quer rodar | Código, `Dockerfile`, `docker-compose.yml`, README de uso |
| `dev` | O grupo | Tudo, inclusive este guia, o plano e as skills |
| `fase/NN-nome` | Quem está na fase | O trabalho da fase, até o merge na `dev` |
| `railway` | A Railway | Código e README de deploy; sem compose |

`main` e `railway` nunca recebem commit à mão: `scripts/publicar.sh` copia da `dev` só os
caminhos listados em `scripts/publicar/`. Detalhes na skill `fluxo-git`.

## As fases

| Fase | Branch | Entrega |
|---|---|---|
| 0 | — | Ambiente, repositório, skills |
| 1 | `fase/01-banco` | PostgreSQL no Docker, migrations, seed conferido |
| 2 | `fase/02-backend-base` | Projeto Spring Boot, entidades, testes com Testcontainers |
| 3 | `fase/03-seguranca` | Login, JWT em cookie, CSRF, cabeçalhos |
| 4 | `fase/04-api-publica` | Catálogo, detalhe, gêneros, classificações |
| 5 | `fase/05-api-admin` | Painel e CRUDs com as regras de negócio |
| 6 | `fase/06-api-incremento` | Filtros combinados, ordenação, paginação, notas, sessão deslizante |
| 7 | `fase/07-revisao-backend` | Revisão de segurança e simplificação |
| 8 | `fase/08-front-base` | React com a identidade DJVI e componentes base |
| 9 | `fase/09-telas-publicas` | 6 telas públicas iguais ao protótipo |
| 10 | `fase/10-telas-admin` | Login e 5 telas do administrador |
| 11 | `fase/11-docker` | Banco + aplicação em 2 containers |
| 12 | `fase/12-railway` | Publicação na Railway |
| 13 | `fase/13-incremento-final` | Upload de capa, desempenho, navegadores, testes do front |
| 14 | `fase/14-entrega` | READMEs finais e versão 1.0 |

## Skills do Claude Code

Criadas para este projeto (em `.claude/skills/`):

| Skill | O que garante |
|---|---|
| `djvi-identidade` | Telas fiéis ao protótipo e à marca DJVI (tokens, componentes, tom de voz) |
| `react-padroes` | Arquitetura, acessibilidade, responsividade, segurança e desempenho no React |
| `spring-api-padroes` | Camadas, JPA sem N+1, JWT em cookie, CSRF, erros, testes |
| `railway-deploy` | Dockerfile, compose e Railway sem pegadinhas |
| `fluxo-git` | Branches, commits e publicação |
| `readme-didatico` | READMEs claros para quem nunca viu o projeto |

Instaladas pelo `setup-skills.sh`: `context7`, LSPs de Java e TypeScript, `security-guidance`,
`insecure-defaults`, `code-simplifier`, `frontend-design`, `vercel-react-best-practices`,
`web-design-guidelines` e o Playwright MCP. O plano diz qual usar em cada fase, para gastar
o mínimo de tokens.

## Capas e links dos filmes

O seed tem 10 filmes reais. As capas vão em `frontend/public/capas/` (500 × 750 px, JPG).
O jeito mais rápido é o script com o token gratuito do TMDB:

```bash
TMDB_TOKEN="cole-o-token" node scripts/capas-tmdb.mjs
```

Lista dos filmes, nomes dos arquivos e links: `docs/CAPAS_E_LINKS.md`.

## Entrega da versão 1.0

Com a fase 14 integrada na `dev`, você publica e marca a versão:

```bash
git switch dev && git pull
bash scripts/publicar.sh main && bash scripts/publicar.sh railway
git tag -a v1.0.0 main -m "CineGuia 1.0" && git push origin main railway --tags
```

Depois, teste num computador limpo seguindo só o README da `main` e confira o endereço da Railway.

## Mapa das pastas

```
CLAUDE.md                 memória do projeto para o Claude Code
backend/                  API Spring Boot (README próprio)
frontend/                 site React + Vite (README próprio)
Dockerfile                imagem da aplicação (frontend + backend)
docker-compose.yml        banco + aplicação
.env.example              modelo de configuração
setup-skills.sh           instala plugins, skills e MCPs
.claude/                  permissões e skills do projeto
docs/
  PLANO.md                fases com os prompts
  REQUISITOS.md           RF, RN e RNF com categoria e fase
  BANCO_DE_DADOS.md       diagrama e dicionário do banco
  banco/                  scripts SQL testados + filmes-demo.json
  CAPAS_E_LINKS.md        capas e links dos filmes do seed
  prototipo/              protótipo navegável aprovado (fonte da verdade visual)
  design/                 logos e favicon (CineGuia e DJVI)
  originais/              plano do sistema (PDF) e planilha de requisitos
deploy/railway/README.md  vira o README da branch railway
scripts/                  publicar.sh (+ publicar/*.txt), capas-tmdb.mjs, verificar-links.mjs
```

---

Um sistema da **DJVI Sistemas Web** · Dayvid, João Marcos, Vitor e Isabella.

Capas e dados de referência: This product uses the TMDB API but is not endorsed or certified
by TMDB.
