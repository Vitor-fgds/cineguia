---
name: fluxo-git
description: Modelo de branches do CineGuia (main, dev, fase/NN-nome, railway), commits e publicação. Use ao começar ou encerrar uma fase, criar branch, fazer commit, abrir pull request ou publicar nas branches main e railway.
---

# Fluxo de branches

```mermaid
flowchart LR
  F["fase/NN-nome<br/>trabalho em andamento"] -- "pull request" --> D["dev<br/>código + plano + skills"]
  D -- "scripts/publicar.sh main" --> M["main<br/>só o que roda (Docker)"]
  D -- "scripts/publicar.sh railway" --> R["railway<br/>adaptada à Railway"]
  R -- "deploy automático" --> RW(("Railway"))
```

| Branch | O que tem | Quem altera |
|---|---|---|
| `dev` | Tudo: código, plano, skills, `CLAUDE.md`, documentação | Merge das fases (pull request) |
| `fase/NN-nome` | Trabalho em andamento de uma fase, a partir da `dev` | Você e o Claude Code |
| `main` | Só o necessário para rodar com Docker: `backend/`, `frontend/`, `Dockerfile`, `docker-compose.yml`, `.env.example`, README do produto, banco | `scripts/publicar.sh main` |
| `railway` | Igual à `main`, sem docker-compose, com o README de deploy na Railway | `scripts/publicar.sh railway` |

`main` e `railway` não recebem merge: o script copia da `dev` só os caminhos listados em
`scripts/publicar/<alvo>.txt` e cria um commit "publica dev@<hash>". Assim a `main` fica
limpa e a Railway faz deploy automático a cada publicação.

## Abrir uma fase

```bash
git switch dev && git pull
git switch -c fase/NN-nome
```

## Durante a fase

- Commits pequenos, no padrão `tipo(escopo): descrição` em português, no imperativo:
  `feat(filme): cria busca por título`, `fix(auth): renova cookie da sessão`,
  `test(genero): cobre exclusão bloqueada`, `docs(readme): explica a Railway`,
  `chore(docker): adiciona healthcheck`.
- Nunca commitar `.env`, segredos, `node_modules`, `target`, `dist`.
- Antes de cada commit: testes da parte alterada passando.

## Encerrar uma fase

1. `./mvnw -q verify` e/ou `npm run build && npm run lint` passando.
2. Marque o checkbox da fase em `docs/PLANO.md` (commit `docs(plano): conclui fase NN`).
3. Publique e abra o pull request para a `dev`:
   ```bash
   git push -u origin fase/NN-nome
   gh pr create --base dev --fill
   ```
4. Revise o diff no GitHub, faça o merge (`gh pr merge --merge --delete-branch`) e
   `git switch dev && git pull`.

O Claude Code não faz `push`, merge nem publicação: ele prepara e lista o que você deve
conferir. Você roda os comandos acima.

## Publicar

```bash
git switch dev && git pull
bash scripts/publicar.sh main      # atualiza a main
bash scripts/publicar.sh railway   # atualiza a railway (deploy automático)
git push origin main railway
```

O script exige estar na `dev` sem mudanças pendentes e volta para a `dev` no fim.
