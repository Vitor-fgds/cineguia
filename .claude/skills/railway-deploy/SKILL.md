---
name: railway-deploy
description: Empacotamento em Docker e publicação do CineGuia na Railway. Use ao criar ou alterar Dockerfile, .dockerignore, docker-compose.yml, deploy/railway/, variáveis de ambiente de produção, healthcheck, volume de uploads ou ao investigar falha de build/deploy.
---

# Docker e Railway

Uma imagem só (`Dockerfile` na raiz) serve aos dois mundos:
- **Docker local** (`main`): `docker-compose.yml` com `db` (postgres:17-alpine) + `app`.
- **Railway** (`railway`): a Railway constrói o mesmo `Dockerfile`; o banco é o PostgreSQL
  gerenciado da Railway. Nada de `docker-compose` lá.

Antes de escrever, confirme na documentação atual (docs.railway.com) os nomes das variáveis
do PostgreSQL da Railway e o caminho de cada configuração no painel.

## Dockerfile (multi-stage, contexto na raiz)

```dockerfile
# 1) frontend
FROM node:22-alpine AS front
WORKDIR /front
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2) backend (dependências em camada própria para cache)
FROM eclipse-temurin:25-jdk AS back
WORKDIR /app
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY backend/src src
COPY --from=front /front/dist src/main/resources/static
RUN ./mvnw -q -B package -DskipTests

# 3) execução
FROM eclipse-temurin:25-jre
RUN groupadd -r app && useradd -r -g app app && mkdir -p /data/uploads && chown -R app:app /data
WORKDIR /app
COPY --from=back /app/target/*.jar app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 47080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

- `.dockerignore`: `**/node_modules`, `**/target`, `**/dist`, `.git`, `.env`, `.claude`, `docs/originais`.
- `.gitattributes` com `mvnw text eol=lf` e `*.sh text eol=lf`: no Windows, `mvnw` com CRLF
  quebra o build (`/bin/sh^M: not found`).
- SPA: o Spring devolve `index.html` para rotas que não são `/api/**`, `/uploads/**`,
  `/actuator/**` nem arquivos com extensão (controller de fallback ou `ResourceResolver`).

## docker-compose.yml (main)

- Portas: as da tabela "Portas locais" do `CLAUDE.md` (banco 47432, aplicação 47080). Nunca
  publique 5432/8080 no computador, nem 55432.
- `db`: `postgres:17-alpine`, `127.0.0.1:47432:5432`, volume `pgdata`, healthcheck
  `pg_isready -U $${POSTGRES_USER}`, credenciais do `.env`.
- `app`: `build: .`, `depends_on: db: condition: service_healthy`, `env_file: .env`,
  `DB_URL=jdbc:postgresql://db:5432/${POSTGRES_DB}` (5432 é a porta interna da rede do
  Docker), `127.0.0.1:47080:47080`, volume
  `uploads:/data/uploads`, healthcheck em `/actuator/health`, `restart: unless-stopped`.
- `docker compose up -d --build` sobe os dois. `docker compose up -d db` sobe só o banco (dev).

## Railway

**Não use `railway.json`/`railway.toml`.** A Railway descontinuou o Config as Code: serviços
novos não podem usá-lo e os antigos param de lê-lo em 01/12/2026. A configuração fica:
- no **painel** (caminho principal, passo a passo em `deploy/railway/README.md`):
  Settings → Source (repositório + branch `railway`), Settings → Deploy → Healthcheck Path
  `/actuator/health`, Variables, Volumes e Networking → Generate Domain;
- opcionalmente em **Infrastructure as Code** (`.railway/railway.ts`, CLI `railway config`).
  Só crie esse arquivo depois de ler docs.railway.com/infrastructure-as-code e se o grupo pedir.

A Railway detecta o `Dockerfile` da raiz sozinha ("Using detected Dockerfile!" no log).

Variáveis do serviço da aplicação (aba Variables), usando referências ao serviço `Postgres`:

| Variável | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USER` / `DB_PASSWORD` | `${{Postgres.PGUSER}}` / `${{Postgres.PGPASSWORD}}` |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `JWT_SECRET` | `openssl rand -base64 48` (gerado por você, nunca commitado) |
| `ADMIN_NOME`, `ADMIN_EMAIL`, `ADMIN_SENHA` | administrador inicial (senha forte) |
| `CINEGUIA_SEED_DEMO` | `true` para publicar com os 10 filmes de demonstração |
| `COOKIE_SECURE` | `true` |
| `UPLOAD_DIR` | `/data/uploads` (com Volume montado em `/data`) |
| `RAILWAY_RUN_UID` | `0` (só se houver Volume; ver pegadinhas) |

Pegadinhas:
- `DATABASE_URL` da Railway vem no formato `postgresql://user:senha@host/db`, que o JDBC não
  aceita. Por isso montamos `DB_URL` com as variáveis `PG*`.
- A Railway define `PORT`; o Spring usa `server.port=${PORT:47080}` (47080 só fora da Railway).
- HTTPS termina no proxy da Railway: `server.forward-headers-strategy=framework` para o
  Spring saber que a requisição é segura (cookies `Secure`, HSTS).
- O healthcheck só passa depois do Flyway: use timeout de 300 s em Settings → Deploy.
  A Railway só chama o healthcheck durante o deploy, não continuamente.
- Volume da Railway monta como `root` e só existe em tempo de execução (não no build). Com o
  usuário não-root da imagem, a escrita em `/data` falha: defina `RAILWAY_RUN_UID=0` no
  serviço, como a documentação da Railway orienta. Localmente (Docker) o usuário continua
  não-root.
- Plano gratuito/trial tem pouca memória: mantenha `MaxRAMPercentage=75` e evite
  dependências pesadas. Confira os planos vigentes antes de publicar.
- Domínio público: Settings → Networking → Generate Domain.

## Checklist de deploy

- [ ] `docker build .` passa localmente.
- [ ] Projeto isolado: `docker compose -p cineguia-teste up -d --build` com banco zerado,
      `/actuator/health` = UP, login e CRUD funcionam, depois `down -v` só desse projeto.
- [ ] Na Railway: build verde, healthcheck verde, domínio gerado, login com o `ADMIN_*`,
      catálogo com os filmes de demonstração, capas carregando, sessão expira em 30 min.
- [ ] Nenhum segredo no repositório (`git grep -nE "JWT_SECRET=|ADMIN_SENHA="` só no `.env.example`).
