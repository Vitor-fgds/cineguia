# Requisitos do CineGuia

Fonte: "CineGuia — Plano do Sistema" (07/10/2026) e a planilha "Testes e Recursos
Tecnológicos" (aba Classificação), ambos em `docs/originais/`. **Categoria** segue a planilha:
*Executável* entra primeiro; *Incremento* entra depois, numa fase própria.

## Requisitos funcionais

| ID | Requisito | Categoria | Fase | Onde fica |
|---|---|---|---|---|
| RF01 | Catálogo em cartões (capa, título, ano, gênero, classificação) | Executável | 4 · 9 | `GET /api/filmes` · `/filmes`, `/` |
| RF02 | Buscar por título (contém, sem acento) | Executável | 4 · 9 | `?q=` · campo "Buscar por título" |
| RF03 | Filtrar por gênero | Executável | 4 · 9 | `?genero=` · `/generos/:id` |
| RF04 | Filtrar por classificação | Executável | 4 · 9 | `?classificacao=` · filtro do catálogo |
| RF05 | Combinar busca + gênero + classificação | Incremento | 6 · 9 | `Specification` · chips "Filtros ativos" |
| RF06 | Ordenar por título, ano ou nota | Incremento | 6 · 9 | `?ordem=` · "Ordenar por" |
| RF07 | Página do filme (capa, sinopse, gênero, classificação, ano, duração, nota) | Executável | 4 · 9 | `GET /api/filmes/{id}` · `/filmes/:id` |
| RF08 | Botão "Assistir agora" (link do streaming) | Executável | 4 · 9 | `link_streaming` · nova aba |
| RF09 | Paginação do catálogo (8 por página) | Incremento | 6 · 9 | `Pageable` · `.paginacao` |
| RF10 | Login com e-mail e senha | Executável | 3 · 10 | `POST /api/auth/login` · `/admin/login` |
| RF11 | Logout | Executável | 3 · 10 | `POST /api/auth/logout` · botão "Sair" |
| RF12 | Painel administrativo | Executável | 5 · 10 | `GET /api/admin/painel` · `/admin` |
| RF13 | Cadastrar filme | Executável | 5 · 10 | `POST /api/admin/filmes` · `/admin/filmes/novo` |
| RF14 | Listar filmes no admin (busca e filtros) | Executável | 5 · 10 | `GET /api/filmes` · `/admin/filmes` |
| RF15 | Editar filme | Executável | 5 · 10 | `PUT /api/admin/filmes/{id}` · `/admin/filmes/:id/editar` |
| RF16 | Excluir filme (com confirmação) | Executável | 5 · 10 | `DELETE /api/admin/filmes/{id}` · diálogo |
| RF17 | CRUD de gêneros | Executável | 5 · 10 | `/api/admin/generos` · `/admin/generos` |
| RF18 | CRUD de classificações | Executável | 5 · 10 | `/api/admin/classificacoes` · `/admin/classificacoes` |
| RF19 | Capa por URL (v1) e por upload (v2) | URL: Executável · Upload: Incremento | 5 · 13 | `imagem_url` · `POST /api/admin/capas` |
| RF20 | Avaliação de filmes pelo administrador; nota = média | Incremento | 6 · 10 | tabela `avaliacao` · campo "Nota" |

## Regras de negócio

| ID | Regra | Categoria | Garantida em |
|---|---|---|---|
| RN01 | Só administrador autenticado cadastra, edita e exclui | Executável | Security (`/api/admin/**`), rota protegida no React |
| RN02 | Filme com ≥ 1 gênero e exatamente 1 classificação | Executável | DTO (`@NotEmpty generoIds`, `@NotNull classificacaoId`), FK `NOT NULL` |
| RN03 | Título, sinopse, imagem e link obrigatórios | Executável | DTO + `NOT NULL`/`CHECK` no banco + zod |
| RN04 | Link de streaming começa com `http://` ou `https://` | Executável | DTO `@Pattern` + `ck_filme_link_http` + zod |
| RN05 | Sem filme duplicado (título + ano) | Executável | service (409) + índice `uq_filme_titulo_ano` |
| RN06 | Gênero/classificação com filmes não pode ser excluído | Executável | service (409 com quantidade) + `ON DELETE RESTRICT` |
| RN07 | Toda exclusão pede confirmação | Executável | diálogo no React |
| RN08 | Senha criptografada | Executável | BCrypt |
| RN09 | Sessão expira após inatividade | Incremento | JWT de 30 min renovado a cada uso (Fase 6) |

## Requisitos não funcionais

| ID | Requisito | Categoria | Como atendemos |
|---|---|---|---|
| RNF01 | Publicado na web com endereço público | Executável | Railway (branch `railway`), Fase 12 |
| RNF02 | Interface simples; busca e filtros na tela inicial | Executável | Hero com busca, gênero e classificação |
| RNF03 | Celular, tablet e computador | Executável | Breakpoints do protótipo, toque ≥ 44 px, áreas seguras (notch), retrato e paisagem; testes de 320 a 2560 px e zoom de 200% |
| RNF04 | Páginas principais em até 3 s | Incremento | Divisão por rota, gzip, cache, fontes no próprio app, capa do detalhe com prioridade; Lighthouse em `docs/TESTES_NAVEGADORES.md` (Fase 13) |
| RNF05 | Senhas criptografadas, rotas admin protegidas, HTTPS | Executável | BCrypt, Security, HTTPS da Railway + HSTS |
| RNF06 | Validação no servidor (SQL Injection e XSS) | Executável | Bean Validation, JPA parametrizado, React escapa, CSP |
| RNF07 | Chrome, Firefox, Edge e Safari | Incremento | Roteiro manual + Playwright em `docs/TESTES_NAVEGADORES.md` (Fase 13) |
| RNF08 | Código em camadas, versionado no Git | Executável | Pacotes por funcionalidade, fluxo de branches |
| RNF09 | Banco relacional | Executável | PostgreSQL 17 + Flyway |

## Fora do escopo (próximas versões)

Cadastro de usuários comuns, favoritos e "assistir depois", avaliações e comentários de
visitantes, recomendações personalizadas, integração automática com APIs de filmes e
estatísticas de acesso. A tela "Sobre" lista esses itens como "Em breve".
