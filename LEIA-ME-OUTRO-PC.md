# Retomar o CineGuia em outro computador

> [!NOTE]
> Arquivo **temporário**, só na branch `dev`. Apague quando a Fase 1 estiver iniciada:
> `git rm LEIA-ME-OUTRO-PC.md && git commit -m "docs: remove guia temporário" && git push`.

Este guia leva você de um computador sem nada até o primeiro prompt da **Fase 1** (banco e
Docker do banco) do plano. Tempo estimado: 20 minutos, fora o download das ferramentas.

## Sumário

1. [Ferramentas](#1-ferramentas)
2. [Baixar o projeto](#2-baixar-o-projeto)
3. [Criar o arquivo .env](#3-criar-o-arquivo-env)
4. [Instalar plugins e servidores de linguagem](#4-instalar-plugins-e-servidores-de-linguagem)
5. [Abrir o Claude Code e conferir](#5-abrir-o-claude-code-e-conferir)
6. [Iniciar a Fase 1](#6-iniciar-a-fase-1)
7. [Ao terminar a fase](#7-ao-terminar-a-fase)
8. [Solução de problemas](#solução-de-problemas)

## O que já está pronto no repositório

| Item | Onde | Situação |
|---|---|---|
| Código-fonte do kit, plano e documentação | `dev` | Pronto |
| 8 skills do projeto (inclusive `vercel-react-best-practices` e `web-design-guidelines`) | `.claude/skills/` | Pronto, versionadas |
| Lista de plugins e de marketplaces | `.claude/settings.json` | Pronto, falta instalar no PC |
| Playwright MCP | `.mcp.json` | Pronto, o Claude pede sua aprovação |
| `.env` com `JWT_SECRET` | raiz | **Não vai para o Git**: crie no passo 3 |
| `jdtls` (servidor Java do plugin `jdtls-lsp`) | PATH do PC | Opcional agora; só útil com o backend |

A Fase 0 do plano (preparação) já foi feita neste projeto: repositório, branches `main` e
`dev`, kit e skills. Neste PC restam só a instalação das ferramentas e o `.env`.

## 1. Ferramentas

| Ferramenta | Versão | Como verificar |
|---|---|---|
| JDK (Eclipse Temurin ou Zulu) | 25 | `java -version` |
| Node.js | 22.12 ou mais novo | `node -v` |
| Docker Desktop (aberto, com o motor rodando) | qualquer recente | `docker --version` e `docker info` |
| Git (no Windows, inclui o Git Bash) | qualquer recente | `git --version` |
| GitHub CLI | qualquer recente | `gh --version` |
| Claude Code | atualizado | `claude --version` |

Entre na sua conta do GitHub, se ainda não estiver:

```bash
gh auth login
gh auth status
```

Você deve ver `Logged in to github.com account Vitor-fgds`.

## 2. Baixar o projeto

> [!WARNING]
> Clone **fora** do OneDrive e de outras pastas sincronizadas (por exemplo,
> `C:\Users\<voce>\cineguia`). O OneDrive pode corromper o `.git` e sincroniza
> `node_modules` e `target/`, que ficam enormes.

```bash
git clone -b dev https://github.com/Vitor-fgds/cineguia.git
cd cineguia
git status
```

Você deve ver `On branch dev` e `nothing to commit, working tree clean`.

## 3. Criar o arquivo .env

O `.env` guarda senhas e nunca vai para o Git. Copie o modelo:

```bash
cp .env.example .env
```

No PowerShell: `Copy-Item .env.example .env`.

Gere o valor de `JWT_SECRET` e cole na linha `JWT_SECRET=` do `.env`:

```bash
openssl rand -base64 48
```

No PowerShell (se não tiver `openssl`):

```powershell
[Convert]::ToBase64String((1..48 | % { Get-Random -Max 256 }))
```

Troque também `POSTGRES_PASSWORD` e `DB_PASSWORD` por **a mesma senha** (qualquer uma, é só
para uso local). As demais variáveis podem ficar como estão.

> [!TIP]
> Se quiser manter o mesmo `.env` do outro PC, copie o arquivo por um meio seguro
> (pendrive, gerenciador de senhas). Não envie por e-mail, chat nem nuvem pública.

## 4. Instalar plugins e servidores de linguagem

No Windows, use o **Git Bash** (vem com o Git). Na raiz do projeto:

```bash
bash setup-skills.sh
```

O script instala os servidores de linguagem do TypeScript, o marketplace e os 7 plugins
em escopo de projeto. As skills da Vercel e o Playwright MCP **já estão no repositório**;
o script tenta instalá-los de novo. Depois dele, confira:

```bash
git status
```

Você deve ver `nothing to commit, working tree clean`. Se aparecerem arquivos novos ou
alterados em `.claude/` ou `.mcp.json`, são duplicatas do script. Veja o que são antes de apagar:

```bash
git clean -n -d .claude
```

Se forem só duplicatas, `git clean -f -d .claude` e `git restore .claude .mcp.json` voltam ao estado do repositório.

> [!NOTE]
> Se o script avisar `[aviso] não instalou <plugin>`, ignore e instale pelo `/plugin` no
> Claude Code (passo 5). O aviso do `jdtls` pode ser ignorado até a Fase 2.

## 5. Abrir o Claude Code e conferir

```bash
claude
```

Na primeira vez, o Claude pede confirmação de confiança na pasta e aprovação do servidor
`playwright` do `.mcp.json`. Aceite as duas. Depois confira:

| Comando | O que você deve ver |
|---|---|
| `/plugin` | 7 plugins ativos: `jdtls-lsp`, `typescript-lsp`, `context7`, `security-guidance`, `frontend-design`, `code-simplifier`, `insecure-defaults` |
| `/skills` | 8 skills: `djvi-identidade`, `fluxo-git`, `railway-deploy`, `react-padroes`, `readme-didatico`, `spring-api-padroes`, `vercel-react-best-practices`, `web-design-guidelines` |
| `/mcp` | `playwright` e `plugin:context7:context7` |

Ações que dependem de você:

- **Context7:** em `/mcp`, escolha o `context7` e autentique pelo navegador. O Claude
  consulta a documentação de Spring Boot 4, Security 7 e React 19 por ele.
- **Playwright:** se, na primeira vez, pedir navegador, rode `npx playwright install chromium`.
- **Plugin faltando:** se algum não aparecer, instale-o pelo `/plugin` (aba *Discover*),
  escolhendo escopo *project*.

## 6. Iniciar a Fase 1

Escopo (de `docs/PLANO.md`): `docker-compose.yml` só com o banco, migrations
copiadas de `docs/banco/`, links dos filmes verificados e scripts do banco provados num
banco de estudo. **Não cria o projeto Spring.**

Antes de abrir a fase, confirme que o Docker está rodando:

```bash
docker info
```

Crie a branch da fase a partir da `dev` atualizada:

```bash
git switch dev
git pull
git switch -c fase/01-banco
```

Dentro do `claude`, cole o prompt abaixo (é o da Fase 1 do `docs/PLANO.md`):

```text
Fase 1. Leia CLAUDE.md, docs/BANCO_DE_DADOS.md e docs/banco/. Use a skill railway-deploy (só a parte do compose). Não crie o projeto Spring ainda.
1. docker-compose.yml só com o serviço db: postgres:17-alpine, porta 127.0.0.1:47432:5432 (nunca 5432 nem 55432 no computador), volume nomeado pgdata, healthcheck pg_isready, POSTGRES_DB/USER/PASSWORD vindos do .env.
2. Copie sem alterar: docs/banco/01_schema.sql → backend/src/main/resources/db/migration/V1__schema.sql; 02_dados_referencia.sql → V2__dados_referencia.sql; filmes-demo.json → backend/src/main/resources/seed/filmes-demo.json.
3. Rode node scripts/verificar-links.mjs. Para cada link sem status 200, ache a página certa do filme no JustWatch Brasil e corrija filmes-demo.json e 03_demo.sql (docs/banco e a cópia em seed). Se não conseguir confirmar um link, me diga em vez de inventar.
4. Suba o banco e aplique 01, 02 e 03 num banco de estudo, como em docs/BANCO_DE_DADOS.md, para provar os scripts. Apague o banco de estudo no fim.
```

O passo 3 precisa de internet. O Claude não lê `.env` nem `docs/originais/` (regras de
`.claude/settings.json`).

**Como saber que deu certo:**

```bash
docker compose up -d db
docker compose ps
```

Você deve ver o serviço `db` com estado `healthy`.

## 7. Ao terminar a fase

O Claude Code não faz `push` nem merge; você roda. Detalhes na skill `fluxo-git`.

1. Peça ao Claude para marcar a Fase 0 e a Fase 1 em `docs/PLANO.md` (commit `docs(plano): conclui fase 01`).
2. Publique a branch e abra o pull request para a `dev`:

   ```bash
   git push -u origin fase/01-banco
   gh pr create --base dev --fill
   ```

3. Revise o diff no GitHub, faça o merge e volte para a `dev`:

   ```bash
   gh pr merge --merge --delete-branch
   git switch dev
   git pull
   ```

4. Remova este arquivo temporário (comando no topo).

Nunca faça commit direto em `main` ou `railway`: elas só mudam por `scripts/publicar.sh`.

## Solução de problemas

<details>
<summary><code>bash setup-skills.sh</code> não encontra <code>claude</code> ou <code>npx</code></summary>

Feche e abra o Git Bash para ele reler o PATH. Se continuar, confira `where claude` e
`where npx` no PowerShell. O `claude` costuma ficar em `%APPDATA%\npm`.
</details>

<details>
<summary>Docker: <code>failed to connect to the docker API</code></summary>

O Docker Desktop está fechado. Abra o aplicativo, espere o ícone ficar estável e rode
`docker info` de novo.
</details>

<details>
<summary>Porta 47432, 47080 ou 47173 ocupada</summary>

O CineGuia usa portas fora do padrão (tabela "Portas locais" no `CLAUDE.md`) justamente para
não brigar com outro PostgreSQL ou projeto. Se mesmo assim uma delas estiver em uso, veja
quem é com `netstat -ano | findstr :47432` (PowerShell) ou `docker ps`, e pare o processo ou
contêiner. Se o Windows recusar a porta (`An attempt was made to access a socket...`), confira
as faixas reservadas com `netsh interface ipv4 show excludedportrange protocol=tcp`.
</details>

<details>
<summary>Avisos <code>LF will be replaced by CRLF</code> no Git</summary>

São normais no Windows. O `.gitattributes` do projeto cuida das quebras de linha.
</details>

<details>
<summary><code>web-design-guidelines</code> não funciona</summary>

A skill busca as regras em `raw.githubusercontent.com` a cada uso. Precisa de internet.
</details>

<details>
<summary>O Claude não enxerga as skills ou o <code>CLAUDE.md</code></summary>

Você abriu o `claude` na pasta errada. Abra-o na **raiz** do clone (a pasta que contém
`CLAUDE.md` e `.claude/`).
</details>
