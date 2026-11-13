---
name: react-padroes
description: Arquitetura, qualidade, acessibilidade, responsividade e segurança do frontend React do CineGuia. Use ao criar ou revisar páginas, componentes, hooks, cliente HTTP, formulários, rotas ou testes em frontend/.
---

# Padrões do frontend (React 19 + Vite + TS)

Visual: sempre junto com a skill `djvi-identidade`. Esta skill cuida do código.

## Estrutura

```
frontend/src/
  main.tsx, App.tsx            rotas (React Router), QueryClientProvider, AvisosProvider
  styles/                      tokens.css (Tailwind @theme), componentes.css (protótipo)
  api/                         cliente.ts, tipos.ts, filmes.ts, generos.ts, classificacoes.ts, auth.ts, admin.ts
  componentes/                 Marca, Topo, Rodape, LayoutPublico, LayoutAdmin, Capa, Selo, Nota,
                               CardFilme, GradeFilmes, Campo, Selecao, Marcar, Paginacao, Vazio,
                               Migalhas, Dialogo, Avisos, ResumoErros, RotaProtegida
  paginas/publico/             Inicio, Catalogo, Filme, Genero, Sobre, NaoEncontrada
  paginas/admin/               Login, Painel, Filmes, FormFilme, Generos, Classificacoes
  utils/                       formatar.ts (fmtNota, fmtDur, plural), capas.ts (PAL, CAPAS)
```

Rotas iguais às do plano: `/`, `/filmes`, `/filmes/:id`, `/generos/:id`, `/sobre`,
`/admin/login`, `/admin`, `/admin/filmes`, `/admin/filmes/novo`, `/admin/filmes/:id/editar`,
`/admin/generos`, `/admin/classificacoes`, `*`. `BrowserRouter` (não hash). Páginas do admin
com `React.lazy` (o visitante não baixa o código do painel).

## Dados

- TanStack Query para tudo que vem da API (`staleTime` 60 s nas listas públicas).
  Mutations invalidam as chaves afetadas e mostram aviso "Sucesso".
- Estado de filtros do catálogo na URL (`useSearchParams`: `q`, `g`, `c`, `o`, `p`), como no
  protótipo: link compartilhável, botão voltar funciona.
- Busca por título com debounce de 300 ms.
- `api/cliente.ts`: `fetch` com `credentials: 'same-origin'`; envia `X-XSRF-TOKEN` lido do
  cookie `XSRF-TOKEN` em métodos que alteram dados; converte `ProblemDetail` em `ErroApi`
  (`status`, `title`, `detail`, `errors` por campo). 401 em rota `/admin` → sessão expirou:
  limpa o cache de `me` e navega para `/admin/login?expirou=1&volta=<rota>`.

## Formulários

- react-hook-form + zod; o schema espelha as regras do backend (tamanhos, ano 1888..ano+1,
  nota 0–10 com vírgula, link `http(s)://`, ≥ 1 gênero).
- Erros do servidor (`errors` do ProblemDetail) vão para os campos com `setError`.
- Mesmo padrão do protótipo: erro abaixo do campo (`.campo__erro`), `aria-invalid`,
  `aria-describedby`, e caixa `ResumoErros` no topo com links que levam o foco ao campo.
- Desabilite o botão enquanto envia; nunca envie duas vezes.

## Acessibilidade (WCAG 2.2 AA)

- Link "Pular para o conteúdo"; ao trocar de rota, foco em `<main id="conteudo" tabindex="-1">`
  e `document.title` = "`<Tela> | CineGuia`".
- Avisos em região `aria-live="polite"` (erro com `role="alert"`), somem em 6 s e têm "Fechar".
- Diálogo de confirmação (RN07): `role="dialog"`, `aria-modal`, foco preso, `Esc` fecha,
  foco volta ao botão que abriu.
- Imagens decorativas `alt=""`/`aria-hidden`; capa do filme com texto alternativo no detalhe.
- Nada só por cor: selo de classificação tem texto para leitor de tela.

## Responsividade

Regras completas e larguras de teste em `CLAUDE.md` → "Frontend responsivo" (320 a 2560 px+,
retrato e paisagem, toque e teclado). No código:
- Breakpoints do protótipo (560, 700, 860 px, `max-width`) + `max-height: 500px` só para
  celular em paisagem. Grade de filmes `auto-fill minmax(190px,1fr)`, 2 colunas abaixo de
  560 px (em 320 px a capa continua legível). Filtros recolhíveis abaixo de 860 px. Tabelas
  do admin com `.tabela--cartoes` + `data-rotulo` em cada `td`.
- Sem largura fixa em px para containers; `min-width: 0` em filhos de grid/flex com texto
  longo; `overflow-wrap: anywhere` em títulos, e-mails e URLs.
- Alvos de toque ≥ 44×44 px (`.chip`, `.acao` e `.marcar` sobem para 44 px); hover só em
  `@media (hover: hover)`.
- Viewport com `viewport-fit=cover`, sem bloquear zoom; `env(safe-area-inset-*)` no topo,
  rodapé e menu; `dvh`/`svh` em vez de `100vh`; menu aberto e diálogos com rolagem interna.
- Campos com fonte ≥ 16 px e `type`/`inputmode`/`autocomplete` certos (busca `search`,
  e-mail `email`, ano e nota `inputmode="numeric"`/`decimal`, link `url`).
- Imagens com `aspect-ratio: 2/3`, `max-width: 100%`, `loading="lazy"` e `sizes` coerente
  com a grade.

## Segurança no cliente

- Nunca `dangerouslySetInnerHTML`. React já escapa texto (XSS).
- Antes de usar `link_streaming`/`imagem_url` em `href`/`src`, aceite só `https?://` ou `/`
  (defesa extra contra `javascript:`). Links externos: `target="_blank" rel="noopener noreferrer"`
  e texto "(abre em uma nova aba)" para leitor de tela.
- Nenhum token em `localStorage`: a sessão é cookie HttpOnly. O frontend só sabe quem está
  logado por `GET /api/auth/me`.
- Esconder botões não protege nada: o backend é a barreira real.

## Desempenho (RNF04)

- `vite build` com divisão por rota; imagens com `loading="lazy"`, `decoding="async"` e
  `aspect-ratio` reservado (sem salto de layout).
- Prefetch do detalhe no `onMouseEnter`/`onFocus` do cartão (`queryClient.prefetchQuery`).
- Siga `vercel-react-best-practices` para evitar re-render e cascatas de requisição.

## Testes (Fase 13)

Vitest + React Testing Library + `msw` para a API: filtros do catálogo atualizam a URL e a
lista; formulário mostra os erros das RN02–RN05; diálogo de exclusão foca e fecha com Esc;
rota protegida redireciona sem sessão. Não teste detalhes de implementação.
