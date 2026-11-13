# CineGuia — catálogo web de filmes (DJVI Sistemas Web · Engenharia Web, UFVJM 2026/2)

Visitante busca, filtra por gênero e classificação, lê a sinopse e abre o streaming.
Administrador logado mantém filmes, gêneros e classificações. Requisitos: `docs/REQUISITOS.md`.
Telas aprovadas: `docs/prototipo/cineguia-prototipo.html` (protótipo navegável, fonte da verdade
visual). Plano por fases: `docs/PLANO.md`.

## Estrutura

```
/                      Dockerfile (app), docker-compose.yml (db + app), .env.example
/backend               Spring Boot (Maven wrapper) — serve a API /api e, empacotado, o frontend
/frontend              React + Vite + TypeScript
/docs                  PLANO, REQUISITOS, BANCO_DE_DADOS, banco/, prototipo/, design/, produto/
/deploy/railway        README da branch railway (configuração da Railway feita no painel)
/scripts               publicar.sh (dev → main/railway), capas-tmdb.mjs, verificar-links.mjs
```

## Stack (fixa — não trocar sem pedir)

- **Java 25 (JDK 25, Temurin)**, Spring Boot 4.x estável mais recente, Maven wrapper
- Spring Web, Data JPA, Security + OAuth2 Resource Server (JWT HS256 em cookie HttpOnly),
  Bean Validation, Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`),
  Actuator (só `/actuator/health`), springdoc-openapi (Swagger UI)
- PostgreSQL 17 (`postgres:17-alpine` no Docker; PostgreSQL gerenciado na Railway)
- Testes: JUnit 5, Mockito, MockMvc, Testcontainers PostgreSQL com `@ServiceConnection`;
  frontend com Vitest + React Testing Library (Fase 13)
- Frontend (Node 22 LTS, 22.12+; `"engines": {"node": ">=22.12"}` no package.json): React 19, Vite, TypeScript strict, React Router, TanStack Query,
  react-hook-form + zod, `fetch` com cliente próprio, Tailwind CSS v4 só com os tokens DJVI
- Em dúvida sobre API de versão nova (Boot 4, Security 7, Jackson 3, React 19, Tailwind 4,
  Testcontainers 2): consulte o **Context7** antes de escrever. Nada depreciado.

## Identidade visual (obrigatória)

Siga a skill `djvi-identidade` em TODA tarefa de frontend. Resumo: tokens e componentes do
protótipo, Jost/Hanken Grotesk/IBM Plex Mono, cores chapadas (sem gradiente, sombra ou
transparência decorativa), cantos retos, âmbar só como forma, formas geométricas decorativas.
Nada de cores, fontes ou componentes fora do protótipo.

## Regras de domínio (resumo; detalhes em `docs/REQUISITOS.md`)

- Filme: ≥ 1 gênero e exatamente 1 classificação (RN02); título, sinopse, capa e link
  obrigatórios (RN03); link `http(s)://` (RN04); título+ano únicos, sem diferenciar
  maiúsculas e acentos (RN05).
- Gênero/classificação com filmes vinculados não pode ser excluído → 409 (RN06).
- Nota = média das avaliações dos administradores (RF20), lida com `@Formula`.
- Sessão expira após 30 min **sem uso** (RN09): JWT de 30 min renovado a cada requisição.
- Administrador inicial vem das variáveis `ADMIN_*`; senha só BCrypt (RN08).
- Banco: migrations vêm de `docs/banco/`. Migration aplicada nunca é editada (nova `V3__…`).

## Convenções

- Backend: skill `spring-api-padroes`. Frontend: skills `djvi-identidade` e `react-padroes`.
  Deploy: `railway-deploy`. Git/branches: `fluxo-git`. READMEs: `readme-didatico`.
- Código, comentários, mensagens de commit e textos da interface em português.
- Entidades JPA nunca saem do service: a API recebe e devolve DTOs (`record`).
- Segredos só em variáveis de ambiente / `.env` (no `.gitignore`). Nada de senha em código,
  nem valor padrão inseguro em `application.yml`.
- Trabalhe só na branch da fase atual (`fase/NN-nome`). Nunca faça commit em `main` ou
  `railway`: essas branches só mudam por `scripts/publicar.sh` (skill `fluxo-git`).

## Frontend responsivo (requisito RNF03)

De 320 px a 1920 px+, retrato e paisagem, zoom de 200%, teclado.
- Breakpoints do protótipo: **560, 700 e 860 px** (`max-width`, como no CSS original).
- Sem rolagem horizontal da página. Tabelas do admin viram cartões abaixo de 700 px
  (`.tabela--cartoes`). Menu vira botão "Menu" abaixo de 860 px.
- Alvos de toque ≥ 44×44 px; `type`/`inputmode` corretos; `clamp()` para tipografia e espaços.
- Antes de concluir uma tela: confira 360, 768, 1024 e 1440 px (Playwright MCP, se instalado).

## Comandos

```bash
docker compose up -d db                     # dev: só o PostgreSQL
docker compose up -d --build                # sistema completo (banco + app) — após a Fase 11
cd backend && ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev
cd backend && ./mvnw -q verify              # testes (Testcontainers exige Docker)
cd frontend && npm run dev                  # Vite em :5173 com proxy /api e /uploads -> :8080
cd frontend && npm run build && npm run lint && npm test
```

## Economia de tokens (seguir sempre)

- Respostas curtas. Não repita código já escrito nem faça resumos longos no fim.
- Leia só o necessário: `grep`/LSP antes de abrir arquivos; do protótipo, leia apenas o
  trecho da tela em questão (a skill `djvi-identidade` tem o mapa de linhas).
- Builds e testes em modo silencioso (`-q`); mostre só as falhas relevantes.
- Não crie arquivos fora do pedido (nada de `NOTES.md`, `SUMMARY.md`).
- Ao fim de cada fase, marque o checkbox em `docs/PLANO.md`.
