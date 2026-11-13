<p><img src="docs/design/cineguia-logo.svg" alt="CineGuia" width="220"></p>

# CineGuia na Railway

Esta é a branch **`railway`**: o CineGuia pronto para ser publicado na
[Railway](https://railway.com) com endereço público e HTTPS (RNF01). Ela tem o mesmo código
da `main`, sem o `docker-compose.yml`, porque na Railway o banco é o PostgreSQL gerenciado
por ela.

> [!NOTE]
> Rascunho escrito antes do código. Na Fase 12, o Claude Code revisa este guia contra o
> código real e a documentação atual da Railway. Confira os planos e preços vigentes em
> railway.com/pricing antes de publicar.

## Sumário

- [Como fica na Railway](#como-fica-na-railway)
- [Passo a passo](#passo-a-passo)
- [Variáveis](#variáveis)
- [Atualizar o site](#atualizar-o-site)
- [Solução de problemas](#solução-de-problemas)

## Como fica na Railway

```mermaid
flowchart LR
  V["Visitante<br/>navegador"] -- HTTPS --> A["Serviço cineguia<br/>imagem do Dockerfile<br/>React + API Spring"]
  A -- "rede privada" --> P[("PostgreSQL<br/>da Railway")]
  A --- U[("Volume /data<br/>capas enviadas")]
  G["GitHub<br/>branch railway"] -- "deploy automático" --> A
```

- A Railway encontra o `Dockerfile` na raiz e constrói a imagem sozinha.
- O Flyway cria as tabelas no primeiro start. Com `CINEGUIA_SEED_DEMO=true`, entram os 10
  filmes de demonstração.
- A configuração fica no painel. O antigo `railway.json` foi descontinuado pela Railway e não
  vale para serviços novos.

## Passo a passo

1. **Conta**: entre em railway.com com a sua conta do GitHub.
2. **Projeto**: New Project → **Deploy from GitHub repo** → escolha o repositório do
   CineGuia. Autorize o acesso ao repositório se a Railway pedir.
3. **Branch**: no serviço criado, abra **Settings → Source** e troque a branch para
   `railway`. Renomeie o serviço para `cineguia`.
4. **Banco**: no canvas do projeto, **+ New → Database → PostgreSQL**. Deixe o nome
   `Postgres` (as variáveis abaixo usam esse nome).
5. **Variáveis**: no serviço `cineguia`, aba **Variables → Raw Editor**, cole o bloco da
   seção [Variáveis](#variáveis) e troque os valores marcados.
6. **Healthcheck**: **Settings → Deploy → Healthcheck Path** = `/actuator/health` e
   timeout de `300` segundos (o primeiro start roda as migrations).
7. **Volume** (para as capas enviadas pelo painel): clique com o botão direito no serviço →
   **Attach Volume**, caminho `/data`. Mantenha `RAILWAY_RUN_UID=0` nas variáveis.
8. **Endereço**: **Settings → Networking → Generate Domain**. Você recebe algo como
   `cineguia-production.up.railway.app`.
9. **Deploy**: a Railway faz o build e o deploy. Acompanhe em **Deployments → View logs**.
   Você deve ver `Using detected Dockerfile!` no build e `Started CineguiaApplication` no
   deploy.
10. **Teste**: abra o endereço, veja o catálogo, entre em `/admin/login` com o `ADMIN_EMAIL`
    e a `ADMIN_SENHA` que você definiu e cadastre um filme.

## Variáveis

```bash
DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
DB_USER=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
SPRING_PROFILES_ACTIVE=prod
JWT_SECRET=COLE_AQUI_UM_SEGREDO_GERADO
ADMIN_NOME=Seu Nome
ADMIN_EMAIL=voce@exemplo.com
ADMIN_SENHA=COLE_AQUI_UMA_SENHA_FORTE
CINEGUIA_SEED_DEMO=true
COOKIE_SECURE=true
UPLOAD_DIR=/data/uploads
RAILWAY_RUN_UID=0
```

| Variável | Para que serve |
|---|---|
| `DB_*` | Conexão com o PostgreSQL da Railway pela rede privada. O `DATABASE_URL` pronto da Railway não serve ao Java (formato diferente do JDBC). |
| `JWT_SECRET` | Assina a sessão. Gere com `openssl rand -base64 48` (Git Bash, Linux ou macOS). |
| `ADMIN_*` | Cria o primeiro administrador no primeiro start. Use senha com 10 ou mais caracteres. |
| `CINEGUIA_SEED_DEMO` | `true` coloca os filmes de demonstração se o catálogo estiver vazio. |
| `COOKIE_SECURE` | Cookie de sessão só por HTTPS. |
| `UPLOAD_DIR`, `RAILWAY_RUN_UID` | Capas enviadas ficam no Volume. A Railway monta o Volume como root, por isso o processo roda com UID 0. |

> [!WARNING]
> Nunca use na Railway a senha de demonstração `cineguia123`. O site é público.

## Atualizar o site

O deploy acontece sozinho a cada publicação na branch `railway`:

```bash
git switch dev && git pull
bash scripts/publicar.sh railway
git push origin railway
```

## Solução de problemas

<details><summary>Healthcheck falhou</summary>

Abra os logs do deploy. Causas comuns: variável `DB_*` com nome do serviço errado (deve ser
`Postgres`), `JWT_SECRET` vazio, ou timeout curto demais para o primeiro start.
</details>

<details><summary>Login funciona, mas a sessão cai na hora</summary>

Confira `COOKIE_SECURE=true` e se o perfil é `prod` (o Spring precisa saber que a conexão é
HTTPS, pelo `forward-headers-strategy`).
</details>

<details><summary>Capa enviada some depois de um deploy</summary>

Falta o Volume em `/data` ou o `UPLOAD_DIR=/data/uploads`. Sem Volume, o disco do container
é apagado a cada deploy.
</details>

<details><summary>Build falha com "mvnw: not found" ou "^M"</summary>

O `mvnw` foi salvo com fim de linha do Windows. O `.gitattributes` corrige nos próximos
commits: rode `git add --renormalize . && git commit -m "chore: normaliza fins de linha"` na `dev`.
</details>

---

Um sistema da **DJVI Sistemas Web** · Dayvid, João Marcos, Vitor e Isabella.
