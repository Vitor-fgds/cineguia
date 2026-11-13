---
name: spring-api-padroes
description: Padrões de qualidade, segurança e desempenho do backend Spring Boot 4 / Java 25 do CineGuia. Use ao criar ou revisar controllers, services, DTOs, entidades JPA, Specifications, Spring Security/JWT, upload, tratamento de erros, configuração ou testes em backend/.
---

# Padrões do backend (Spring Boot 4.x / Java 25)

## Organização por funcionalidade

`br.com.djvi.cineguia.<feature>` com `Entity`, `Repository`, `Service`, `Controller`, `dto/`.
Features: `filme`, `genero`, `classificacao`, `avaliacao`, `admin` (painel e bootstrap),
`auth`, `upload`, `seed`. Transversais: `config`, `security`, `common/error`.

## Camadas

- **Controller**: só HTTP. `@Valid` no request DTO, chama o service, devolve response DTO.
- **Service**: regras e transações. `@Transactional(readOnly = true)` na classe e
  `@Transactional` nos métodos que escrevem. Injeção por construtor.
- **Repository**: Spring Data JPA. Queries derivadas para o simples; `Specification` para a
  busca combinada (Fase 6); nada de SQL concatenado com entrada do usuário.
- **DTOs**: `record`. Request com Bean Validation igual aos limites do banco (`@Size(max=150)`
  no título, `@Pattern(regexp="^https?://\\S+\\.\\S+$")` no link, `@Min(1888)`,
  `@DecimalMin("0.0") @DecimalMax("10.0")` na nota, `@NotEmpty` em `generoIds`).
  Conversão por `static from(Entity)` no record. Strings com `strip()` antes de validar.
- Java 25: use `record`, `var`, pattern matching e `switch` com setas onde deixar mais claro.

## Endpoints

| Método | Rota | Acesso | Requisito |
|---|---|---|---|
| GET | `/api/filmes?q=&genero=&classificacao=&ordem=titulo\|ano\|nota&pagina=0&tamanho=8` | público | RF01–RF06, RF09 |
| GET | `/api/filmes/{id}` · `/api/filmes/{id}/relacionados?limite=4` | público | RF07, RF08 |
| GET | `/api/generos` · `/api/generos/{id}` (com `qtdFilmes`) | público | RF03 |
| GET | `/api/classificacoes` (com `qtdFilmes`) | público | RF04 |
| POST | `/api/auth/login` · `/api/auth/logout` · GET `/api/auth/me` | — | RF10, RF11 |
| GET | `/api/admin/painel` | admin | RF12 |
| GET/POST/PUT/DELETE | `/api/admin/filmes[/{id}]` | admin | RF13–RF16, RF20 |
| POST/PUT/DELETE | `/api/admin/generos[/{id}]` · `/api/admin/classificacoes[/{id}]` | admin | RF17, RF18 |
| POST | `/api/admin/capas` (multipart) | admin | RF19 |

Paginação: `tamanho` máximo 50, ordenação estável (desempate por `id`).

## JPA e desempenho

- `ddl-auto=validate` (Flyway é dono do schema); `open-in-view=false`.
- `@ManyToOne(fetch = LAZY)`; `@ManyToMany` filme↔gênero via `filme_genero` como `Set`.
- Nota média: `@Formula("(select round(avg(a.nota), 1) from avaliacao a where a.filme_id = id)")
  BigDecimal nota;` — ordenável por `Sort.by("nota")`.
- Evite N+1: `@EntityGraph(attributePaths = {"classificacao", "generos"})` nas listagens ou
  `hibernate.default_batch_fetch_size=50`.
- Busca sem acento: `cb.like(cb.function("f_unaccent", String.class, cb.lower(root.get("titulo"))), "%"+normalizado+"%")`,
  escapando `%` e `_` do termo.
- Perfil `dev`: `logging.level.org.hibernate.SQL=DEBUG`.

## Segurança (Spring Security 7 — confirme a API no Context7)

- **Login**: `POST /api/auth/login` (JSON `email`, `senha`) autentica com
  `AuthenticationManager` (`UserDetailsService` por e-mail, `BCryptPasswordEncoder`).
  Erro sempre genérico: "E-mail ou senha incorretos." Limite simples de tentativas por
  IP+e-mail (ex.: 5 por minuto → 429).
- **JWT** (HS256, `NimbusJwtEncoder`/`NimbusJwtDecoder` com `JWT_SECRET` ≥ 32 bytes em
  Base64, sem valor padrão): `sub` = id do admin, `exp` = agora + 30 min. Vai no cookie
  `CG_SESSAO` (`HttpOnly`, `SameSite=Strict`, `Path=/`, `Secure` quando `COOKIE_SECURE=true`).
  Nunca no corpo da resposta nem em `localStorage`.
- **Resource server** com `BearerTokenResolver` que lê o cookie. **RN09**: filtro após a
  autenticação reemite o cookie quando o token tem mais de 5 min — expira só após 30 min
  sem uso. Logout apaga o cookie (`Max-Age=0`).
- **CSRF ligado** para SPA (cookie `XSRF-TOKEN` legível + header `X-XSRF-TOKEN`;
  `csrf.spa()` no Security 7). Login também exige o token.
- `/api/admin/**` exige autenticação; GETs públicos liberados; `/actuator/health` liberado;
  Swagger liberado só se `SPRINGDOC_ENABLED=true` (padrão `false` em `prod`).
- 401/403 em JSON `ProblemDetail`, nunca redirect.
- **CORS** desligado por padrão (mesma origem). `APP_CORS_ORIGINS` (lista separada por
  vírgula) libera um frontend hospedado à parte, com `allowCredentials=true`.
- **Cabeçalhos**: CSP `default-src 'self'; img-src 'self' https: data:; style-src 'self'
  'unsafe-inline' https://fonts.googleapis.com; font-src https://fonts.gstatic.com;
  script-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'`,
  `X-Content-Type-Options`, `Referrer-Policy: strict-origin-when-cross-origin`, HSTS em `prod`.
  (`'unsafe-inline'` em estilos só porque o protótipo usa `style=""` nas formas decorativas.)
- **Admin inicial**: `AdminBootstrap` (`ApplicationRunner`) cria o administrador com
  `ADMIN_NOME`, `ADMIN_EMAIL`, `ADMIN_SENHA` se a tabela estiver vazia; recusa senha com
  menos de 10 caracteres em `prod`. Nunca loga a senha.

## Upload de capa (RF19, Fase 13)

`POST /api/admin/capas` multipart, máximo 2 MB (`spring.servlet.multipart.max-file-size`).
Confira o tipo pelos **bytes mágicos** (JPEG, PNG, WebP), não pela extensão; nome aleatório
(`UUID` + extensão); salve em `UPLOAD_DIR` (`/data/uploads`); sirva em `/uploads/**` com
`Content-Type` fixo e `nosniff`. Devolve `{ "url": "/uploads/<uuid>.webp" }`.

## Seed de demonstração

`SeedDemo` (`ApplicationRunner`, depois do `AdminBootstrap`) roda só com
`CINEGUIA_SEED_DEMO=true` e catálogo vazio: lê `classpath:seed/filmes-demo.json`, cria os
filmes, vínculos de gênero e as avaliações do administrador inicial, numa transação.

## Erros

`@RestControllerAdvice` com `ProblemDetail` (RFC 9457), mensagens em português:
validação → 400 com `errors: { campo: mensagem }`; não encontrado → 404; título+ano
duplicado (RN05) → 409 com `errors.titulo`; gênero/classificação em uso (RN06) → 409 com
`detail` "O gênero Drama tem 5 filmes vinculados."; JSON inválido → 400; upload inválido →
415/413; genérico → 500 sem stack trace.

## Configuração

`application.yml` lê `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_*` **sem
fallback**. `server.port=${PORT:47080}` (portas em `CLAUDE.md`), `server.forward-headers-strategy=framework`,
`server.compression.enabled=true`. Perfis: `dev` (log SQL, Swagger, seed), `prod` (Railway
e Docker: sem Swagger, `COOKIE_SECURE`, HSTS).

## Testes (mínimo que garante robustez)

Integração com Testcontainers + `@ServiceConnection` (mesmas migrations do real). Cobrir:
catálogo com filtros combinados e ordenação por nota; RN02–RN06 (400/409); login certo e
errado; 401 sem cookie; CSRF ausente → 403; expiração deslizante (token antigo é reemitido);
upload com bytes falsos → 415. Não testar getters nem CRUD trivial um a um.
