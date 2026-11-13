<p align="center">
  <img src="../docs/design/cineguia-logo.svg" alt="CineGuia" height="56">
</p>

# CineGuia · backend

API em Spring Boot que atende o catálogo de filmes e, no pacote final, também serve o site
React. Este guia é para quem vai mexer no código do servidor.

![Java 25](https://img.shields.io/badge/Java-25-11242f?style=flat-square&labelColor=e3a21a)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-11242f?style=flat-square&labelColor=e3a21a)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-11242f?style=flat-square&labelColor=e3a21a)
![Flyway](https://img.shields.io/badge/Flyway-migrations-11242f?style=flat-square&labelColor=e3a21a)

## Sumário

- [Visão geral](#visão-geral)
- [Pré-requisitos](#pré-requisitos)
- [Rodar](#rodar)
- [Entrar como administrador](#entrar-como-administrador)
- [Endpoints](#endpoints)
- [Configuração](#configuração)
- [Testar](#testar)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Banco](#banco)
- [Solução de problemas](#solução-de-problemas)
- [Créditos](#créditos)

## Visão geral

- API REST em `/api`, com DTOs (`record`): as entidades JPA nunca saem do service.
- Login de administrador com JWT HS256 em cookie `HttpOnly`; a sessão expira após 30 minutos
  **sem uso** (o token é renovado a cada requisição).
- Proteção CSRF, cabeçalhos de segurança, limite de tentativas de login e erros em
  `ProblemDetail`, em português.
- O Flyway é dono do schema; o Hibernate só confere (`ddl-auto: validate`).
- Empacotada no `Dockerfile`, a aplicação serve também o site React e as capas em `/uploads`.

```mermaid
flowchart LR
  N["Navegador"] --> A["App Spring Boot<br/>API /api + site React"]
  A --> P[("PostgreSQL 17")]
  A --- U[("Pasta de capas<br/>UPLOAD_DIR")]
```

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
   6 classificações e 12 gêneros; com `CINEGUIA_SEED_DEMO=true`, a aplicação também cadastra os
   10 filmes de demonstração.

> [!NOTE]
> A porta 47080 também é usada pelo container `app` do `docker compose up -d --build`. Rode um
> ou o outro, não os dois ao mesmo tempo (`docker compose stop app`).

## Entrar como administrador

Na primeira subida a API cria o administrador com `ADMIN_NOME`, `ADMIN_EMAIL` e `ADMIN_SENHA`
(a senha fica só como hash BCrypt). Para testar o login pelo Swagger:

1. No `.env`, deixe `SPRINGDOC_ENABLED=true` e reinicie a API. O `.env.example` traz `false`, e o
   valor do `.env` vale mais que o padrão do perfil `dev`.
2. Abra `http://localhost:47080/swagger-ui.html`.
3. Rode `GET /api/auth/me`: deve dar **401**.
4. Rode `POST /api/auth/login` com o e-mail e a senha do `.env`: deve dar **200** e gravar o cookie `CG_SESSAO`.
5. Rode `GET /api/auth/me` de novo: agora **200**.

O token nunca aparece no corpo da resposta. Depois de 5 senhas erradas no mesmo minuto, o
login responde **429**. Toda escrita (`POST`, `PUT`, `DELETE`) exige o cabeçalho
`X-XSRF-TOKEN` com o valor do cookie `XSRF-TOKEN`; o Swagger já faz isso sozinho.

## Endpoints

Rotas públicas não pedem login. As de `/api/admin` exigem a sessão do administrador.

| Método e caminho | Para que serve | Acesso |
|---|---|---|
| `GET /api/filmes` | Lista paginada. Parâmetros: `q`, `genero`, `classificacao`, `ordem` (`titulo`, `ano` ou `nota`), `pagina`, `tamanho` (padrão 8, máximo 50) | Público |
| `GET /api/filmes/{id}` | Detalhe do filme | Público |
| `GET /api/filmes/{id}/relacionados` | Filmes parecidos (`limite` opcional) | Público |
| `GET /api/generos` · `GET /api/generos/{id}` | Gêneros | Público |
| `GET /api/classificacoes` | Classificações | Público |
| `GET /actuator/health` | Saúde (só o `status`) | Público |
| `GET /uploads/**` | Capas enviadas pelo painel | Público |
| `POST /api/auth/login` | Entra e grava o cookie de sessão | Público |
| `POST /api/auth/logout` | Encerra a sessão | Público |
| `GET /api/auth/me` | Dados de quem está logado | Administrador |
| `GET /api/admin/painel` | Números e filmes recentes do painel | Administrador |
| `GET /api/admin/filmes/{id}` | Filme no formato do formulário | Administrador |
| `POST /api/admin/filmes` · `PUT /api/admin/filmes/{id}` | Cria e edita. O campo `nota` (0 a 10) é opcional e grava a avaliação de quem está logado | Administrador |
| `DELETE /api/admin/filmes/{id}` | Exclui o filme | Administrador |
| `POST /api/admin/generos` · `PUT` · `DELETE /api/admin/generos/{id}` | Mantém gêneros; excluir um gênero com filmes vinculados dá **409** | Administrador |
| `POST /api/admin/classificacoes` · `PUT` · `DELETE /api/admin/classificacoes/{id}` | Igual, para classificações | Administrador |
| `POST /api/admin/capas` | Envia a imagem da capa (`multipart/form-data`, até 2 MB) e devolve o endereço | Administrador |

O Swagger (`/swagger-ui.html`) mostra os campos de cada pedido e resposta.

## Configuração

A aplicação lê estas variáveis (o `.env.example` da raiz traz um exemplo de cada). `DB_*`,
`JWT_SECRET` e `ADMIN_*` não têm valor padrão: sem elas, a aplicação não sobe.

| Variável | Para que serve | Exemplo |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL | `jdbc:postgresql://localhost:47432/cineguia` |
| `JWT_SECRET` | Segredo da sessão (Base64, 32 bytes ou mais) | saída de `openssl rand -base64 48` |
| `ADMIN_NOME`, `ADMIN_EMAIL`, `ADMIN_SENHA` | Administrador inicial (só se não houver nenhum) | `Maria Silva`, `maria@cineguia.com` |
| `SPRING_PROFILES_ACTIVE` | `dev` (padrão do `.env.example`) ou `prod` | `dev` |
| `PORT` | Porta da API (a Railway define sozinha) | `47080` |
| `SPRINGDOC_ENABLED` | Liga o Swagger. No perfil `prod` fica sempre desligado | `true` |
| `CINEGUIA_SEED_DEMO` | `true` cadastra os 10 filmes se o catálogo estiver vazio | `true` |
| `COOKIE_SECURE` | `true` só atrás de HTTPS | `false` |
| `UPLOAD_DIR` | Pasta das capas enviadas | `./uploads` |
| `APP_CORS_ORIGINS` | Domínios do site, só se ele estiver em outro endereço | vazio |
| `CLIENT_IP_HEADER` | Cabeçalho com o IP real atrás de proxy (Railway: `X-Real-IP`) | vazio |

No perfil `prod`, a senha do administrador precisa ter 10 ou mais caracteres e não pode ser
`cineguia123`.

## Testar

```bash
cd backend
./mvnw -q verify
```

Os testes sobem um PostgreSQL 17 descartável com o Testcontainers, então o **Docker precisa
estar ligado**. Eles não usam o banco do `docker compose` nem o seu `.env`.

Você deve ver o Maven terminar sem mensagem de erro. Os relatórios ficam em `target/surefire-reports/`.

## Estrutura de pastas

```
src/main/java/br/com/djvi/cineguia/
  CineguiaApplication.java     ponto de entrada
  config/                      propriedades do bloco "cineguia" e rotas do site (SpaConfig)
  classificacao/ genero/       entidade, repository, service e controllers de cada tabela
  filme/ avaliacao/            filmes, busca com filtros e a nota (média das avaliações)
  admin/                       painel do administrador
  security/                    JWT em cookie, CSRF, CSP, CORS, limite de tentativas
  auth/                        login, logout e /api/auth/me
  upload/                      envio de capas
  seed/                        filmes de demonstração (SeedDemo)
  common/                      DTOs de página e GlobalExceptionHandler (ProblemDetail em português)
src/main/resources/
  application*.yml             configuração base e perfis dev e prod
  db/migration/                V1 (tabelas) e V2 (dados de referência)
  seed/filmes-demo.json        os 10 filmes de demonstração
```

Migration aplicada nunca é editada: mudanças no banco entram como uma nova `V3__...`.

## Banco

```mermaid
erDiagram
    CLASSIFICACAO ||--o{ FILME : "classifica"
    FILME ||--|{ FILME_GENERO : "tem"
    GENERO ||--o{ FILME_GENERO : "agrupa"
    FILME ||--o{ AVALIACAO : "recebe"
    ADMINISTRADOR ||--o{ AVALIACAO : "dá"

    CLASSIFICACAO {
        int id PK
        varchar nome UK
        varchar descricao
    }
    GENERO {
        int id PK
        varchar nome UK
    }
    FILME {
        int id PK
        varchar titulo
        text sinopse
        varchar imagem_url
        varchar link_streaming
        varchar plataforma
        smallint ano_lancamento
        smallint duracao_min
        int classificacao_id FK
    }
    FILME_GENERO {
        int filme_id PK, FK
        int genero_id PK, FK
    }
    ADMINISTRADOR {
        int id PK
        varchar nome
        varchar email UK
        varchar senha_hash
    }
    AVALIACAO {
        int id PK
        int filme_id FK
        int administrador_id FK
        numeric nota
    }
```

Dicionário e regras em [`docs/BANCO_DE_DADOS.md`](../docs/BANCO_DE_DADOS.md); scripts em
[`docs/banco/`](../docs/banco).

## Solução de problemas

<details>
<summary>Falha ao iniciar: <code>Could not resolve placeholder</code></summary>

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

Outra instância da API ou o container `app` está no ar. Encerre-o em vez de trocar a porta:
`docker compose stop app`, ou `lsof -i :47080` / `netstat -ano | findstr :47080`.
</details>

<details>
<summary>O Swagger dá 404</summary>

Ponha `SPRINGDOC_ENABLED=true` no `.env` e reinicie. No perfil `prod` ele nunca fica no ar.
</details>

<details>
<summary>Erro 403 ao enviar <code>POST</code>, <code>PUT</code> ou <code>DELETE</code></summary>

Falta o cabeçalho `X-XSRF-TOKEN` com o valor do cookie `XSRF-TOKEN`. Faça primeiro um `GET`
para receber o cookie. Pelo Swagger isso é automático.
</details>

<details>
<summary>Testes falham com "Could not find a valid Docker environment"</summary>

O Docker não está rodando. Abra o Docker Desktop e rode `./mvnw -q verify` de novo.
</details>

<details>
<summary>A capa enviada não aparece</summary>

Confira se `UPLOAD_DIR` aponta para uma pasta com permissão de escrita. Os arquivos saem em
`/uploads/...`. No Docker, a pasta é o volume `uploads`.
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

Capas e dados de referência: This product uses the TMDB API but is not endorsed or certified
by TMDB.
