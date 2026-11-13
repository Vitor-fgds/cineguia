<p align="center">
  <img src="../docs/design/cineguia-logo.svg" alt="CineGuia" height="56">
</p>

# CineGuia · backend

API em Spring Boot que atende o catálogo de filmes. Nesta fase ela já sobe, conversa com o
PostgreSQL, responde `/actuator/health` e tem login de administrador por cookie. Os endpoints
do catálogo chegam nas próximas fases.

![Java 25](https://img.shields.io/badge/Java-25-11242f?style=flat-square&labelColor=e3a21a)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-11242f?style=flat-square&labelColor=e3a21a)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-11242f?style=flat-square&labelColor=e3a21a)

## Pré-requisitos

| Ferramenta | Versão | Como verificar |
|---|---|---|
| JDK (Temurin ou Zulu) | 25 | `java -version` |
| Docker | qualquer recente | `docker --version` |

O Maven não precisa estar instalado: o projeto traz o Maven wrapper (`mvnw`).

## Rodar

1. Na **raiz** do projeto, crie o `.env` e preencha o `JWT_SECRET` (o `.env.example` explica como gerar).

   ```bash
   cp .env.example .env
   ```

2. Suba o banco. Ele fica em `127.0.0.1:47432`.

   ```bash
   docker compose up -d db
   ```

3. Suba a API com o perfil `dev`. Ele lê o `.env` da raiz sozinho.

   ```bash
   cd backend
   ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev
   ```

   No PowerShell, troque `./mvnw` por `.\mvnw.cmd`.

4. Confira a saúde da aplicação:

   ```bash
   curl localhost:47080/actuator/health
   ```

   Você deve ver `{"status":"UP"}`. Na primeira subida o Flyway cria as tabelas e carrega
   6 classificações e 12 gêneros.

## Entrar como administrador

Na primeira subida a API cria o administrador com `ADMIN_NOME`, `ADMIN_EMAIL` e `ADMIN_SENHA`
(a senha fica só como hash BCrypt). Para testar o login pelo Swagger:

1. Abra `http://localhost:47080/swagger-ui.html` (só existe com `SPRINGDOC_ENABLED=true`, o padrão do `dev`).
2. Rode `GET /api/auth/me`: deve dar **401**.
3. Rode `POST /api/auth/login` com o e-mail e a senha do `.env`: deve dar **200** e gravar o cookie `CG_SESSAO`.
4. Rode `GET /api/auth/me` de novo: agora **200**.

A sessão dura 30 minutos e o token nunca aparece no corpo da resposta. Depois de 5 senhas
erradas no mesmo minuto, o login responde **429**.

## Testar

```bash
cd backend
./mvnw -q verify
```

Os testes sobem um PostgreSQL 17 descartável com o Testcontainers, então o **Docker precisa
estar ligado**. Eles não usam o banco do `docker compose` nem o seu `.env`.

Você deve ver o Maven terminar sem mensagem de erro. Os relatórios ficam em `target/surefire-reports/`.

## Configuração

A aplicação lê estas variáveis (o `.env.example` da raiz traz um exemplo de cada).
As quatro primeiras e as `ADMIN_*` não têm valor padrão: sem elas, a aplicação não sobe.

| Variável | Para que serve |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL |
| `JWT_SECRET` | Segredo da sessão (Base64, 32 bytes ou mais) |
| `ADMIN_NOME`, `ADMIN_EMAIL`, `ADMIN_SENHA` | Administrador inicial |
| `PORT` | Porta da API (padrão 47080) |
| `SPRINGDOC_ENABLED` | Liga o Swagger (padrão: ligado no `dev`, desligado no `prod`) |
| `CINEGUIA_SEED_DEMO`, `COOKIE_SECURE`, `APP_CORS_ORIGINS`, `UPLOAD_DIR` | Usadas nas fases seguintes |

## Estrutura

```
src/main/java/br/com/djvi/cineguia/
  CineguiaApplication.java     ponto de entrada
  config/                      propriedades do bloco "cineguia" do application.yml
  classificacao/ genero/       entidade + repository de cada tabela
  admin/ filme/ avaliacao/
  security/                    JWT em cookie, CSRF, CSP, CORS, limite de tentativas
  auth/                        login, logout e /api/auth/me
  common/error/                GlobalExceptionHandler: erros em ProblemDetail, em português
src/main/resources/
  application*.yml             configuração base e perfis dev e prod
  db/migration/                V1 (tabelas) e V2 (dados de referência)
```

Migration aplicada nunca é editada: mudanças no banco entram como uma nova `V3__...`.

## Solução de problemas

<details>
<summary>Falha ao iniciar: <code>cineguia.jwtSecret</code> ou <code>Could not resolve placeholder</code></summary>

Falta uma variável no `.env` (o `JWT_SECRET` vem vazio no `.env.example`). Preencha e suba de novo.
</details>

<details>
<summary>Falha ao conectar no banco</summary>

Confira se o container está de pé (`docker compose ps`) e se `DB_URL` aponta para
`localhost:47432`. Se a porta estiver ocupada, veja quem a usa: `netstat -ano | findstr :47432`
(Windows) ou `lsof -i :47432` (Linux/macOS).
</details>

<details>
<summary>Porta 47080 ocupada</summary>

Outra instância da API provavelmente ficou aberta. Encerre-a em vez de trocar a porta:
`netstat -ano | findstr :47080`.
</details>

<details>
<summary>Testes falham com "Could not find a valid Docker environment"</summary>

O Docker não está rodando. Abra o Docker Desktop e rode `./mvnw -q verify` de novo.
</details>

<details>
<summary><code>mvnw</code> dá erro de <code>\r</code> no Linux ou no Docker</summary>

O arquivo ficou com fim de linha do Windows (CRLF). O `.gitattributes` da raiz força LF;
rode `git add --renormalize .` e faça o checkout do arquivo de novo.
</details>

<details>
<summary>Flyway: "Migration checksum mismatch"</summary>

Alguém editou uma migration já aplicada. Desfaça a edição e crie uma nova `V3__...`. Em dev,
se o banco só tem dados de teste, `docker compose down -v` apaga o volume e recomeça do zero.
</details>

## Créditos

DJVI Sistemas Web (Dayvid, João Marcos, Vitor, Isabella) · Engenharia Web, UFVJM.
