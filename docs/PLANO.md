# Plano de desenvolvimento do CineGuia com Claude Code

15 fases (0 a 14). Cada fase tem **uma branch** (`fase/NN-nome`), **uma sessão limpa** do
Claude Code e um **pull request** para a `dev`. As fases seguem a planilha de requisitos:
primeiro os itens *Executáveis*, depois os de *Incremento*.

## Rotina de cada fase

```bash
git switch dev && git pull
git switch -c fase/NN-nome          # nome indicado em cada fase
claude                              # na raiz do repositório
```

1. `/clear` (sessão limpa) e **Plan Mode** (`Shift+Tab` até aparecer "plan mode").
2. Cole o prompt da fase. Leia o plano que o Claude Code propõe, ajuste e aprove.
3. Revise o diff, rode os testes e confira a seção **Verifique**.
4. Feche a fase (skill `fluxo-git`): marque o checkbox aqui, `git push`, pull request para a
   `dev`, merge.

**Modelo**: planeje e revise com Opus; implemente com Sonnet (`/model`).
**Tokens**: `/context` mostra o que ocupa a janela. Desative plugins que a fase não usa
(tabela abaixo) com `/plugin`. `/compact` se a fase ficar longa.

## Skills e plugins por fase

| Skill / plugin | Para quê | Fases |
|---|---|---|
| `fluxo-git` (projeto) | Branches, commits, publicação | todas |
| `spring-api-padroes` (projeto) | Camadas, JPA, segurança, erros, testes do backend | 2–7, 13 |
| `djvi-identidade` (projeto) | Identidade visual fiel ao protótipo | 8–10, 13 |
| `react-padroes` (projeto) | Arquitetura, acessibilidade, responsividade do React | 8–10, 13 |
| `railway-deploy` (projeto) | Dockerfile, compose, Railway | 1, 11, 12 |
| `readme-didatico` (projeto) | READMEs | 2, 11, 12, 14 |
| `context7` | Documentação atual de Spring Boot 4, Security 7, React 19, Tailwind 4 | 2–13 |
| `jdtls-lsp`, `typescript-lsp` | Navegar no código sem ler arquivos inteiros (economia) | 2–13 |
| `security-guidance` | Alerta de padrões inseguros enquanto edita | 3–13 |
| `insecure-defaults` (Trail of Bits) | Auditoria de configurações inseguras | 7, 12 |
| `/security-review` (embutido) | Revisão de segurança do diff | 7, 13 |
| `code-simplifier` | Simplificar sem mudar comportamento | 7, 13 |
| `frontend-design` | Técnica de interface (a direção visual já é o protótipo) | 8–10 |
| `vercel-react-best-practices` | Desempenho do React | 9, 10, 13 |
| `web-design-guidelines` | Revisão de acessibilidade e UX das telas | 10, 13 |
| Playwright MCP | Abrir as telas e comparar com o protótipo em várias larguras | 9, 10, 13 |

---

## [ ] Fase 0 — Preparação (manual)

1. Instale: **JDK 25** (Eclipse Temurin), **Node 22 LTS (22.12 ou mais novo)**, **Docker Desktop**, **Git**,
   **GitHub CLI** (`gh`) e o **Claude Code** atualizado.
   Confira: `java -version` (25), `node -v` (v22.12+), `docker --version`, `gh auth status`.
2. Crie o repositório no GitHub (privado) e as branches:
   ```bash
   git clone https://github.com/<voce>/cineguia.git && cd cineguia
   git commit --allow-empty -m "chore: início do CineGuia"
   git branch -M main && git push -u origin main
   git switch -c dev
   # copie TODO o conteúdo deste kit para a raiz (inclusive .claude/, .gitignore, .gitattributes, .env.example)
   git add -A && git commit -m "docs: kit de desenvolvimento e plano"
   git push -u origin dev
   ```
3. Rode `bash setup-skills.sh` (Windows: Git Bash). Abra `claude` e confira `/plugin`,
   `/skills`, `/mcp`. Faça commit do que o script criou em `.claude/` e `.mcp.json`.
4. `cp .env.example .env` e preencha o `JWT_SECRET` (comando no próprio arquivo).
5. Capas: siga `docs/CAPAS_E_LINKS.md` (pode ser feito a qualquer momento antes da Fase 9).
6. Crie a conta na Railway com o GitHub (sem publicar nada ainda).

---

## [x] Fase 1 — Banco e Docker do banco · `fase/01-banco`

```
Fase 1. Leia CLAUDE.md, docs/BANCO_DE_DADOS.md e docs/banco/. Use a skill railway-deploy (só a parte do compose). Não crie o projeto Spring ainda.
1. docker-compose.yml só com o serviço db: postgres:17-alpine, porta 127.0.0.1:47432:5432 (nunca 5432 nem 55432 no computador), volume nomeado pgdata, healthcheck pg_isready, POSTGRES_DB/USER/PASSWORD vindos do .env.
2. Copie sem alterar: docs/banco/01_schema.sql → backend/src/main/resources/db/migration/V1__schema.sql; 02_dados_referencia.sql → V2__dados_referencia.sql; filmes-demo.json → backend/src/main/resources/seed/filmes-demo.json.
3. Rode node scripts/verificar-links.mjs. Para cada link sem status 200, ache a página certa do filme no JustWatch Brasil e corrija filmes-demo.json e 03_demo.sql (docs/banco e a cópia em seed). Se não conseguir confirmar um link, me diga em vez de inventar.
4. Suba o banco e aplique 01, 02 e 03 num banco de estudo, como em docs/BANCO_DE_DADOS.md, para provar os scripts. Apague o banco de estudo no fim.
```

**Verifique**: `docker compose up -d db` e `docker compose ps` (db *healthy*, porta `127.0.0.1:47432->5432`).

---

## [x] Fase 2 — Esqueleto do backend · `fase/02-backend-base`

```
Fase 2. Use as skills spring-api-padroes e readme-didatico. Consulte o Context7 para Spring Boot 4 (versão estável mais recente no start.spring.io), Flyway, springdoc e Testcontainers 2.
Crie backend/ com Maven wrapper, Java 25, groupId br.com.djvi, artifactId cineguia, pacote br.com.djvi.cineguia, classe CineguiaApplication. Dependências: web, data-jpa, validation, flyway + flyway-database-postgresql, postgresql, actuator, springdoc-openapi, security, oauth2-resource-server, testcontainers-postgresql.
- application.yml conforme a seção Configuração da skill (variáveis sem fallback); perfis dev e prod; Actuator expõe só health.
- Entidades JPA de todas as tabelas (Filme com @Formula da nota e @ManyToMany com Genero via filme_genero; Avaliacao), repositories e GlobalExceptionHandler com ProblemDetail em português.
- Segurança provisória: tudo liberado só no perfil dev (a Fase 3 substitui).
- Teste de integração com Testcontainers: contexto sobe, schema valida (ddl-auto=validate), existem 6 classificações e 12 gêneros.
- backend/README.md curto: como rodar e testar.
```

**Verifique**: `./mvnw -q verify` passa; `./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev`
sobe e `curl localhost:47080/actuator/health` responde `{"status":"UP"}`.

---

## [x] Fase 3 — Segurança · `fase/03-seguranca`

```
Fase 3. Use a skill spring-api-padroes (seção Segurança). Consulte o Context7 para Spring Security 7: csrf.spa(), resource server com JWT HS256 e BearerTokenResolver lendo cookie.
Implemente: AdminBootstrap (variáveis ADMIN_*), POST /api/auth/login, POST /api/auth/logout, GET /api/auth/me, cookie CG_SESSAO com JWT de 30 min, CSRF para SPA, limite de tentativas de login, cabeçalhos de segurança e CSP, CORS por APP_CORS_ORIGINS, /api/admin/** protegido, 401/403 em ProblemDetail. Sem renovação deslizante ainda (RN09 é da Fase 6).
Testes: login certo (cookie HttpOnly e SameSite=Strict), senha errada (mensagem genérica, sem revelar se o e-mail existe), 401 sem cookie, 403 sem CSRF, 429 após 5 tentativas, logout apaga o cookie, bootstrap não duplica o admin.
```

**Verifique**: os testes passam; no Swagger (`/swagger-ui.html`), `GET /api/auth/me` dá 401
antes do login e 200 depois.

---

## [x] Fase 4 — API pública (executáveis) · `fase/04-api-publica`

```
Fase 4. Use a skill spring-api-padroes. Implemente a API pública só com os itens Executável de docs/REQUISITOS.md: RF01–RF04, RF07, RF08.
- GET /api/filmes com UM filtro por vez (q, genero ou classificacao), por queries derivadas/@Query; ordem por título; sem paginação ainda (a Fase 6 troca por Specification + Pageable). FilmeResumo: id, titulo, anoLancamento, imagemUrl, classificacao {id, nome}, generos [{id, nome}].
- GET /api/filmes/{id} (FilmeDetalhe: + sinopse, duracaoMin, linkStreaming, plataforma; a nota entra na Fase 6) e GET /api/filmes/{id}/relacionados (mesmo gênero, até 4).
- GET /api/generos, /api/generos/{id} e /api/classificacoes com qtdFilmes, numa consulta agregada (sem N+1).
- SeedDemo (skill, seção Seed) para ter os 10 filmes no perfil dev.
Testes de integração: cada filtro, 404 de filme inexistente, busca sem acento ("compadecida", "acao" não deve quebrar).
```

**Verifique**: `curl "localhost:47080/api/filmes?q=cidade"` devolve Cidade de Deus.

---


## [x] Fase 5 — API administrativa (executáveis) · `fase/05-api-admin`

```
Fase 5. Use a skill spring-api-padroes. Implemente RF12–RF18 e RF19 só por URL, com RN01–RN07.
- GET /api/admin/painel: totais (filmes, cadastrados no mês, gêneros, gêneros sem filme, classificações, administradores) e os 5 filmes mais recentes.
- CRUD de filmes: FilmeRequest com generoIds e classificacaoId; imagemUrl aceita https://... ou /capas/... ou /uploads/...; RN05 → 409 em errors.titulo comparando sem maiúsculas e acentos; atualizadoEm muda a cada edição. GET /api/admin/filmes/{id} devolve os dados do formulário.
- CRUD de gêneros e classificações com nome único (409) e RN06 (409 com a quantidade de filmes vinculados).
Testes: RN02 a RN06 com status e mensagem esperados; 401 em todas as rotas /api/admin sem login.
```

**Verifique**: no Swagger, depois do login, crie um filme duplicado (Interestelar, 2014) e
veja o 409; tente excluir o gênero Drama e veja o 409 com a quantidade.

---

## [x] Fase 6 — API: incremento · `fase/06-api-incremento`

```
Fase 6. Use a skill spring-api-padroes. Implemente os itens Incremento do backend em docs/REQUISITOS.md: RF05, RF06, RF09, RF20 e RN09.
- Troque os filtros isolados por Specification combinando q + genero + classificacao; ordem titulo|ano|nota (nota decrescente, nulos por último, desempate por título e id); Pageable com tamanho padrão 8 e máximo 50. Resposta: { itens, pagina, tamanho, totalItens, totalPaginas }.
- RF20: nota média (@Formula) em FilmeResumo e FilmeDetalhe; FilmeRequest ganha nota opcional, que grava (upsert) a avaliação do administrador logado; GET /api/admin/filmes/{id} devolve minhaNota.
- RN09: renovação deslizante do cookie (skill, seção Segurança): a sessão só expira após 30 min sem uso.
Testes: combinações de filtros, ordenação por nota, página além do fim, upsert da avaliação e média com dois administradores, token com mais de 5 min é reemitido, token vencido dá 401.
```

---

## [ ] Fase 7 — Revisão do backend · `fase/07-revisao-backend`

Rode em sessões separadas e peça correção só do que for real:

```
/security-review
```
```
Use a skill insecure-defaults para auditar backend/, docker-compose.yml e .env.example.
```
```
Use o agente code-simplifier nos pacotes filme e security; não mude comportamento. Rode ./mvnw -q verify no fim.
```

---

## [ ] Fase 8 — Fundação do frontend · `fase/08-front-base`

```
Fase 8. Use as skills djvi-identidade, react-padroes e frontend-design (esta só pela técnica: a direção visual já é o protótipo; não proponha outra).
Crie frontend/ com Vite + React 19 + TypeScript strict, React Router, TanStack Query, react-hook-form + zod, Tailwind v4 (plugin do Vite) e ESLint. Vite com server.port 47173 e preview.port 47174, ambos com strictPort: true; proxy /api e /uploads → http://localhost:47080. index.html com o viewport do CLAUDE.md (viewport-fit=cover, sem bloquear zoom).
1. Porte tokens e CSS do protótipo para styles/tokens.css e styles/componentes.css, como diz a djvi-identidade. Fontes, favicon e logos conforme a skill. Aplique já as regras de "Frontend responsivo" do CLAUDE.md que valem para todo o site: alvos de toque de 44 px, hover só em (hover: hover), safe-area, dvh.
2. utils/formatar.ts e utils/capas.ts portados do protótipo.
3. Componentes base listados na react-padroes, com os mesmos nomes de classe do protótipo.
4. api/cliente.ts (CSRF, ProblemDetail, 401) e api/auth.ts com useSessao.
5. Todas as rotas com páginas provisórias (só o título); a 404 já pronta; "Pular para o conteúdo" e foco no main a cada troca de rota.
6. Página /componentes-dev, só em modo dev, mostrando todos os componentes e as capas de frontend/public/capas.
```

**Verifique**: `npm run dev` e abra `/componentes-dev` ao lado do protótipo
(`docs/prototipo/cineguia-prototipo.html` no navegador). Botões, campos, chips, selos,
capas e avisos devem ser idênticos. DevTools (`F12` → modo dispositivo) em 320, 390,
844×390 (paisagem), 768, 1024, 1440 e 2560 px: nada cortado, nenhuma rolagem horizontal,
botões e chips com 44 px de altura no mínimo.

---

## [ ] Fase 9 — Telas públicas · `fase/09-telas-publicas`

```
Fase 9. Use as skills djvi-identidade, react-padroes e vercel-react-best-practices.
Implemente as 6 telas públicas idênticas ao protótipo, lendo só o trecho de cada tela pelo mapa da djvi-identidade: Início, Catálogo, Detalhe do filme, Filmes por gênero, Sobre e 404. Dados sempre da API (nada fixo no código).
- Início: busca + gênero + classificação no hero (RNF02), composição com 3 capas, "Três passos", atalhos por gênero, 5 destaques por nota, faixa âmbar.
- Catálogo: estado na URL, chips de filtros ativos, "Limpar filtros", ordenação, 8 por página, estado vazio, filtros recolhíveis no celular.
- Detalhe: "Assistir agora" (nova aba; mostra plataforma ou domínio), ficha técnica, "Filmes parecidos".
- Gênero: faixa âmbar, troca rápida de gênero, ordenação.
- Sobre: igual ao protótipo + linha de crédito do TMDB (skill readme-didatico, Créditos) em t-small mudo.
No fim, sirva o protótipo (npx -y serve docs/prototipo -l 47050) e use o Playwright MCP para comparar cada tela do React com a do protótipo em 390 e 1440 px. Depois confira cada tela em todas as larguras de "Frontend responsivo" do CLAUDE.md (320 a 2560 px, celular em paisagem, zoom de 200%). Corrija as diferenças.
```

---

## [ ] Fase 10 — Login e telas do administrador · `fase/10-telas-admin`

```
Fase 10. Use as skills djvi-identidade, react-padroes e web-design-guidelines.
Implemente Login e as 5 telas do administrador idênticas ao protótipo: Painel, Lista de filmes, Formulário de filme (cadastro e edição), Gêneros e Classificações.
- Login: avisos de sessão expirada (?expirou=1) e de saída (?saiu=1), volta para a rota pedida. A caixa "Para testar" só aparece em modo dev (import.meta.env.DEV), nunca em produção.
- Painel: troque o cartão "Sessão e dados do protótipo" por um cartão "Sessão" (sem os botões de simulação).
- Formulário: prévia do cartão ao vivo, resumo de erros com links, regras do cadastro na lateral, campo Nota (avaliação do admin logado). Capa: modo "Informar URL" funcionando; o modo "Enviar arquivo" entra na Fase 13 (deixe-o oculto até lá).
- Exclusões com diálogo de confirmação (RN07); gênero/classificação em uso abre "Não é possível excluir" com "Ver os filmes" (RN06).
- Tabelas viram cartões abaixo de 700 px.
No fim, compare com o protótipo pelo Playwright MCP em 390 e 1440 px, confira as larguras de "Frontend responsivo" do CLAUDE.md (formulário e diálogos também em 844×390) e rode a revisão web-design-guidelines nas 6 telas.
```

**Verifique**: roteiro completo como administrador: entrar, cadastrar, editar, tentar
duplicar, excluir com confirmação, criar e excluir gênero vazio, tentar excluir Drama, sair.

---

## [ ] Fase 11 — Aplicação completa em Docker · `fase/11-docker`

Objetivo: qualquer computador com **apenas Docker e Git** roda o sistema: dois containers,
banco e aplicação.

```
Fase 11. Use as skills railway-deploy e readme-didatico. Consulte o Context7 para as imagens.
1. Dockerfile multi-stage na raiz (modelo da skill), .dockerignore, fallback da SPA no Spring e Security liberando os arquivos estáticos com /api protegido. O modo dev com Vite continua igual.
2. docker-compose.yml: mantenha o db e adicione o app (skill). "docker compose up -d --build" sobe os dois; "docker compose up -d db" continua subindo só o banco. Volume uploads em /data/uploads.
3. docs/produto/README.md (vira o README da main): início rápido só com Docker e Git, Windows e Linux/macOS, login de demonstração, roteiro de uso, diagrama do banco, solução de problemas.
Validação obrigatória: pare o ambiente dev (docker compose stop) e rode num projeto isolado com banco zerado: docker compose -p cineguia-teste up -d --build. Os dois containers ficam healthy; /actuator/health = UP; http://localhost:47080 abre o Início com os 10 filmes; login com ADMIN_*; cadastrar e excluir um filme; ./mvnw -q verify e npm run build passam. No fim: docker compose -p cineguia-teste down -v (só o projeto de teste). Liste o que eu devo testar à mão.
```

**Verifique** num computador de colega, só com Docker: clone, `git switch dev`,
`cp .env.example .env`, preencha o `JWT_SECRET`, `docker compose up -d --build`.

---

## [ ] Fase 12 — Railway · `fase/12-railway`

```
Fase 12. Use as skills railway-deploy, readme-didatico e insecure-defaults. Confira na documentação atual da Railway (WebFetch em docs.railway.com) as variáveis do PostgreSQL e onde fica cada configuração no painel.
1. Ajustes de produção válidos também para Docker: server.port=${PORT:47080}, forward-headers-strategy=framework, perfil prod (sem Swagger, HSTS, cookie Secure), compressão, cache longo para /assets/** e no-cache para index.html.
2. Revise deploy/railway/README.md contra o código real (passo a passo no painel, variáveis, Volume, domínio, solução de problemas).
3. Revise scripts/publicar/main.txt e scripts/publicar/railway.txt para os caminhos reais.
4. Rode insecure-defaults nas configurações de prod.
Não use a CLI da Railway nem faça push. No fim, liste os passos que eu devo fazer no painel.
```

**Depois do merge na `dev`** (você):

```bash
git switch dev && git pull
bash scripts/publicar.sh main && bash scripts/publicar.sh railway
git push origin main railway
```

Siga `deploy/railway/README.md` (na `dev`) para criar o projeto na Railway apontando para a
branch `railway`. **Verifique** no endereço público: catálogo, capas, login com a senha
forte, cadastro, HTTPS (cadeado) e sessão que expira após 30 min parada.

---

## [ ] Fase 13 — Incremento final · `fase/13-incremento-final`

```
Fase 13. Itens restantes de docs/REQUISITOS.md: RF19 (upload), RNF04, RNF07 e testes do frontend. Skills spring-api-padroes, djvi-identidade, react-padroes, vercel-react-best-practices, web-design-guidelines.
1. Upload de capa (spring-api-padroes, seção Upload) e o modo "Enviar arquivo" do formulário igual ao protótipo: arrastar e soltar, prévia, JPG/PNG/WebP até 2 MB, mensagens de erro do protótipo.
2. RNF04: meça Início, Catálogo e Detalhe com Lighthouse (npx -y lighthouse http://localhost:47080 --only-categories=performance, mobile e desktop) na imagem Docker; corrija até ficar abaixo de 3 s, ou registre o que impede.
3. RNF07 + RNF03: docs/TESTES_NAVEGADORES.md com o roteiro manual (Chrome, Firefox, Edge, Safari; inclua um celular Android e um iPhone/iPad reais, se houver) e rode as telas no Playwright com chromium, firefox e webkit, usando também os perfis de dispositivo com toque (iPhone, Pixel, iPad, em retrato e paisagem). Nenhuma tela pode ter rolagem horizontal de 320 a 2560 px.
4. Vitest + React Testing Library + msw (react-padroes, seção Testes).
5. /security-review do diff da fase.
```

Depois do merge: publique `main` e `railway` de novo (comandos da Fase 12).

---

## [ ] Fase 14 — Documentação e entrega · `fase/14-entrega`

```
Fase 14. Use a skill readme-didatico. Revise e complete os cinco READMEs da tabela da skill. Confira cada comando contra o código atual (rode-os). Atualize docs/BANCO_DE_DADOS.md se o schema mudou e marque os checkboxes deste plano.
```

Entrega (você):

```bash
git switch dev && git pull
bash scripts/publicar.sh main && bash scripts/publicar.sh railway
git tag -a v1.0.0 main -m "CineGuia 1.0" && git push origin main railway --tags
```

Teste final num computador limpo seguindo só o README da `main`, e no endereço da Railway.

---

## Dicas de economia de tokens

- `/clear` entre fases; `/compact` se uma fase ficar longa.
- Prompts curtos que apontam para arquivos gastam menos que colar texto.
- Do protótipo, peça só o trecho da tela (mapa de linhas na skill `djvi-identidade`).
- `-q` em Maven e testes; peça só as falhas.
- `docs/originais/` está bloqueado para leitura do Claude Code (PDF e planilha custam
  muitos tokens); os requisitos já estão em `docs/REQUISITOS.md`.
- Não aceite planos que criem arquivos de resumo.
