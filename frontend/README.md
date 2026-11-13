<p align="center">
  <img src="../docs/design/cineguia-logo.svg" alt="CineGuia" height="56">
</p>

# CineGuia · frontend

O site do CineGuia: catálogo público e painel do administrador, em React. Este guia é para
quem vai mexer nas telas.

![React 19](https://img.shields.io/badge/React-19-11242f?style=flat-square&labelColor=e3a21a)
![Vite](https://img.shields.io/badge/Vite-8-11242f?style=flat-square&labelColor=e3a21a)
![TypeScript](https://img.shields.io/badge/TypeScript-strict-11242f?style=flat-square&labelColor=e3a21a)
![Tailwind CSS 4](https://img.shields.io/badge/Tailwind%20CSS-4-11242f?style=flat-square&labelColor=e3a21a)

## Sumário

- [Visão geral](#visão-geral)
- [Pré-requisitos](#pré-requisitos)
- [Início rápido](#início-rápido)
- [Comandos](#comandos)
- [Telas e rotas](#telas-e-rotas)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Identidade visual e responsividade](#identidade-visual-e-responsividade)
- [Testes](#testes)
- [Solução de problemas](#solução-de-problemas)
- [Créditos](#créditos)

## Visão geral

- React 19 com TypeScript estrito, React Router, TanStack Query e react-hook-form com zod.
- Chamadas à API com `fetch`, num cliente próprio (`src/api/cliente.ts`).
- Estilo com Tailwind CSS 4, usando só os tokens da identidade DJVI (`src/styles/tokens.css`).
- Em desenvolvimento, o Vite serve o site e repassa `/api` e `/uploads` para o backend.
  No pacote final, o `npm run build` gera a pasta `dist/`, que o `Dockerfile` copia para dentro
  da aplicação Spring.

```mermaid
flowchart LR
  N["Navegador<br/>localhost:47173"] --> V["Vite dev"]
  V -- "/api e /uploads (proxy)" --> A["Backend Spring<br/>localhost:47080"]
  A --> P[("PostgreSQL 17")]
```

## Pré-requisitos

| Ferramenta | Versão | Como verificar |
|---|---|---|
| Node.js | 22.12 ou mais nova (LTS 22) | `node -v` |
| npm | vem com o Node | `npm -v` |
| Backend no ar | porta 47080 | `curl localhost:47080/actuator/health` |

O backend e o banco sobem como descrito em [`backend/README.md`](../backend/README.md).

## Início rápido

1. Suba o banco e o backend (veja o README do backend). Você deve ver `{"status":"UP"}` em
   `http://localhost:47080/actuator/health`.
2. Instale as dependências:

   ```bash
   cd frontend
   npm ci
   ```

3. Suba o site em modo desenvolvimento:

   ```bash
   npm run dev
   ```

4. Abra [http://localhost:47173](http://localhost:47173). Você deve ver o Início com os filmes
   de demonstração.

## Comandos

| Comando | O que faz |
|---|---|
| `npm run dev` | Servidor de desenvolvimento em `:47173`, com proxy para o backend |
| `npm run build` | Confere os tipos (`tsc -b`) e gera `dist/` |
| `npm run preview` | Serve o `dist/` em `:47174` (também com proxy) |
| `npm run lint` | ESLint |
| `npm test` | Vitest, uma execução |

As portas são fixas (`strictPort`): se estiverem ocupadas, o Vite falha em vez de trocar de porta.

## Telas e rotas

| Rota | Tela | Acesso |
|---|---|---|
| `/` | Início | Público |
| `/filmes` | Catálogo com busca, filtros, ordenação e paginação | Público |
| `/filmes/:id` | Detalhe do filme e **Assistir agora** | Público |
| `/generos` · `/generos/:id` | Gêneros e filmes de um gênero | Público |
| `/sobre` | Sobre o CineGuia | Público |
| `*` | Página não encontrada | Público |
| `/admin/login` | Login do administrador | Público |
| `/admin` | Painel | Administrador |
| `/admin/filmes` | Lista de filmes | Administrador |
| `/admin/filmes/novo` · `/admin/filmes/:id/editar` | Formulário de filme, com envio de capa | Administrador |
| `/admin/generos` | Gêneros | Administrador |
| `/admin/classificacoes` | Classificações | Administrador |
| `/componentes-dev` | Vitrine dos componentes | Só em `npm run dev` |

As rotas de administrador passam por `RotaProtegida`: sem sessão, o site leva ao login.

## Estrutura de pastas

```
src/
  main.tsx, App.tsx     ponto de entrada e tabela de rotas
  api/                  cliente fetch, tipos e uma função por recurso da API
  componentes/          peças reutilizáveis (CardFilme, Dialogo, Campo, Paginacao...)
  paginas/
    publico/            telas do visitante
    admin/              login e telas do administrador
    dev/                vitrine de componentes (só em desenvolvimento)
  hooks/                useDialogo, useTitulo
  utils/                formatação e endereço das capas
  styles/               tokens.css (cores, fontes) e componentes.css (classes do protótipo)
  test/                 dados de apoio e testes de tela
public/                 favicon, logo da DJVI e capas dos filmes de demonstração
```

## Identidade visual e responsividade

- As telas seguem o protótipo aprovado, `docs/prototipo/cineguia-prototipo.html`: mesmas cores
  chapadas, fontes (Jost, Hanken Grotesk, IBM Plex Mono), cantos retos e componentes.
- Nada de cores, fontes ou componentes fora do protótipo.
- O site funciona de 320 px a telas grandes, sem rolagem horizontal. Os pontos de quebra do
  protótipo são 560, 700 e 860 px. Alvos de toque têm pelo menos 44 × 44 px.

## Testes

Vitest com Testing Library e msw (que simula a API, sem precisar do backend):

```bash
npm test
```

Os testes ficam em `src/test/telas/` e cobrem o catálogo, o formulário de filme, a exclusão com
confirmação e a rota protegida.

## Solução de problemas

<details>
<summary><code>Port 47173 is already in use</code></summary>

Outro Vite está aberto. Veja quem usa a porta e encerre: `lsof -i :47173` (Linux/macOS) ou
`netstat -ano | findstr :47173` (Windows). Não troque o número.
</details>

<details>
<summary>A tela abre, mas sem filmes, e o terminal mostra <code>ECONNREFUSED</code></summary>

O backend não está no ar em `localhost:47080`. Suba o banco e a API e recarregue a página.
</details>

<details>
<summary><code>npm ci</code> reclama da versão do Node</summary>

O projeto pede Node 22.12 ou mais novo (`engines` no `package.json`). Atualize com `nvm`
ou pelo instalador do Node e rode `node -v`.
</details>

<details>
<summary>Uma capa não aparece</summary>

As capas de demonstração ficam em `public/capas/`. Capas enviadas pelo painel vêm de `/uploads`,
que o Vite repassa ao backend: confira se ele está no ar e se `UPLOAD_DIR` é gravável.
</details>

<details>
<summary>Erro 403 ao salvar</summary>

O navegador precisa do cookie `XSRF-TOKEN`. Recarregue a página e acesse sempre por
`localhost:47173` no desenvolvimento.
</details>

## Créditos

DJVI Sistemas Web (Dayvid, João Marcos, Vitor, Isabella) · Engenharia Web, UFVJM.

Capas e dados de referência: This product uses the TMDB API but is not endorsed or certified
by TMDB.
