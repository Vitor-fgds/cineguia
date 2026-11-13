# Testes de navegadores, telas e desempenho

Cobre **RNF03** (celular, tablet e computador), **RNF04** (páginas em até 3 s) e **RNF07**
(Chrome, Firefox, Edge e Safari). Duas partes: o que foi medido de forma automática na
Fase 13 e o roteiro manual para repetir em aparelhos reais.

- [1. Resultados automáticos](#1-resultados-automáticos)
- [2. Roteiro manual](#2-roteiro-manual)
- [3. Como repetir a parte automática](#3-como-repetir-a-parte-automática)

## 1. Resultados automáticos

Medidos em 13/11/2026 contra a imagem Docker (`docker compose up -d --build`), banco com os
10 filmes de demonstração.

### RNF04: Lighthouse (categoria Desempenho)

```bash
npx -y lighthouse http://localhost:47080/filmes/1 --only-categories=performance \
  --chrome-flags="--headless=new" [--preset=desktop]
```

| Página | Aparelho | Nota | FCP | LCP | CLS |
|---|---|---|---|---|---|
| Início `/` | celular | 100 | 0,8 s | 0,8 s | 0 |
| Início `/` | desktop | 100 | 0,2 s | 0,2 s | 0 |
| Catálogo `/filmes` | celular | 100 | 0,8 s | 0,8 s | 0,012 |
| Catálogo `/filmes` | desktop | 100 | 0,2 s | 0,7 s | 0 |
| Detalhe `/filmes/1` | celular | 92 | 0,8 s | **3,3 s** | 0 |
| Detalhe `/filmes/1` | desktop | 100 | 0,2 s | 0,7 s | 0 |

**Todas as páginas ficam abaixo de 3 s, exceto o Detalhe no perfil de celular do Lighthouse
(LCP 3,3 s).** Esse perfil *simula* 4G lento (1,6 Mb/s, 150 ms de latência) e uma CPU 4× mais
lenta; no mesmo teste sem simulação o LCP real é de ~0,3 s.

O que foi corrigido (antes → depois, Detalhe no celular):

| Problema encontrado | Correção | Efeito |
|---|---|---|
| CSS do Google Fonts bloqueava a renderização e a execução do JavaScript | Fontes Jost, Hanken Grotesk e IBM Plex Mono servidas pelo próprio app (`@fontsource`, só alfabeto latino) e `preload` das três principais; CSP sem domínios do Google | FCP 1,6 s → 0,8 s |
| Capa do detalhe com `loading="lazy"`, descoberta só depois da API | `Capa` com `prioritaria` (`loading="eager"` + `fetchpriority="high"`) | descoberta imediata |
| Rodapé pulava quando "Carregando…" dava lugar ao conteúdo (CLS 0,86) | Espaço reservado de uma tela e espera pelos filmes parecidos | CLS 0,86 → 0 |

**O que impede os 3 s no Detalhe simulado:** a capa só pode ser pedida depois que a API
devolve o filme (HTML → JavaScript → `/api/filmes/1` → imagem de 128 KB, quatro idas e
voltas em sequência numa rede simulada de 1,6 Mb/s). Para baixar mais seria preciso entregar
os dados do filme dentro do HTML (renderização no servidor) ou recomprimir as capas (teste
com JPEG progressivo qualidade 72: só 24% menor). Fica como melhoria futura; o requisito é
atendido em rede normal.

### RNF03: rolagem horizontal de 320 a 2560 px

Script Playwright (ver [seção 3](#3-como-repetir-a-parte-automática)) abre **14 telas**
(8 públicas e 6 de administrador, logado) em **10 tamanhos**: 320×700, 360×740, 390×844,
412×915, 768×1024, 1024×768, 1440×900, 1920×1080, 2560×1300 e 844×390 (celular em paisagem),
e confere `scrollWidth ≤ clientWidth`.

| Navegador / perfil | Combinações | Rolagem horizontal | Alvos de toque < 44 px |
|---|---|---|---|
| Chromium (Chrome e Edge) | 140 | nenhuma | n/a (mouse) |
| Firefox | 140 | nenhuma | n/a (mouse) |
| Pixel 7, retrato e paisagem (Chromium com toque) | 28 | nenhuma | nenhum |
| WebKit (Safari) 10 tamanhos | — | **pendente** | n/a |
| iPhone 15 e iPad (gen 7), retrato e paisagem (WebKit com toque) | — | **pendente** | **pendente** |

> [!IMPORTANT]
> **WebKit pendente:** o computador de desenvolvimento não tem as bibliotecas que o WebKit
> exige (`libevent-2.1-7t64` e `libmanette-0.2-0`) e instalá-las precisa de `sudo`. Depois de
> `sudo npx playwright install-deps webkit`, rode `node teste.mjs webkit` e
> `node teste.mjs perfis` (seção 3) e preencha as duas últimas linhas. Enquanto isso, o
> Safari só tem a cobertura do roteiro manual abaixo.

Zoom de 200% em 1280 px equivale a 640 px de largura útil: está dentro da faixa já medida.

### Outros testes automáticos da fase

| O que | Onde | Como rodar |
|---|---|---|
| Upload de capa: PNG válido, bytes falsos com nome `.jpg` (415), sem sessão (401), sem CSRF (403) | `backend/.../upload/CapaIntegracaoTest` | `cd backend && ./mvnw -q verify` |
| CSRF obrigatório em POST/PUT/DELETE de admin | `backend/.../security/CsrfAdminIntegracaoTest` | idem |
| 413 acima de 2 MB e arquivo servido com `nosniff` e cache longo | verificado à mão na imagem Docker (o MockMvc não aplica o limite do servidor) | `curl -F arquivo=@grande.png …` |
| Catálogo, formulário (RN02 a RN05 e envio de capa), diálogo de exclusão, rota protegida | `frontend/src/test/telas/` (Vitest + Testing Library + msw) | `cd frontend && npm test` |

## 2. Roteiro manual

Faça em cada combinação da tabela do fim desta seção. Use a imagem Docker
(`docker compose up -d --build`, endereço `http://localhost:47080`) ou o endereço da Railway.
Em celular real, abra o endereço público da Railway (ou `http://IP-DO-PC:47080` na mesma rede
Wi-Fi, com `ports` do compose ajustado para `0.0.0.0` só durante o teste).

### Preparação

- [ ] Navegador na versão estável mais recente (anote a versão).
- [ ] Zoom em 100%; extensões desligadas ou janela anônima.
- [ ] Banco com os filmes de demonstração e o login do administrador à mão.

### Visitante

1. [ ] **Início**: busca por "cidade" e botão **Buscar** abrem o catálogo já filtrado.
2. [ ] **Catálogo**: digitar na busca atualiza a lista em ~0,3 s e a URL (`?q=`); escolher
   gênero e classificação mostra os chips "Filtros ativos"; **Limpar filtros** volta ao início.
3. [ ] Ordenar por título, ano e nota; paginação (próxima, anterior, número da página).
4. [ ] **Detalhe**: sinopse, selo de classificação, nota, filmes parecidos. **Assistir agora**
   abre o streaming em outra aba.
5. [ ] **Gêneros**: lista e página de um gênero.
6. [ ] Endereço inexistente (`/xyz`) mostra a página 404 com link de volta.
7. [ ] Botão Voltar do navegador devolve os filtros do catálogo.
8. [ ] Fontes corretas (títulos em Jost, texto em Hanken Grotesk, números em IBM Plex Mono).

### Administrador

1. [ ] `/admin` sem login leva ao login e volta à página pedida depois de entrar.
2. [ ] Entrar com senha errada mostra o erro; com a certa abre o painel.
3. [ ] **Cadastrar filme** com capa por **Enviar arquivo**: escolher um JPG, PNG e WebP (a
   prévia do cartão mostra a imagem); **arrastar e soltar** um arquivo sobre a zona.
4. [ ] Arquivo `.txt` ou `.gif` mostra "Use uma imagem JPG, PNG ou WebP."; arquivo acima de
   2 MB mostra "A imagem passa de 2 MB. Escolha um arquivo menor."
5. [ ] **Informar URL** troca o campo; salvar sem capa mostra o resumo de erros com link.
6. [ ] Tentar o mesmo título e ano mostra o erro no campo Título (RN05).
7. [ ] Editar o filme, trocar a capa, salvar; a capa nova aparece no catálogo.
8. [ ] Excluir filme: o diálogo prende o foco, **Esc** cancela, **Sim, excluir** remove.
9. [ ] Excluir o gênero Drama mostra "Não é possível excluir" com **Ver os filmes** (RN06).
10. [ ] **Sair** volta ao catálogo e `/admin` pede login de novo.

### Em tela de toque (celular e tablet)

1. [ ] Retrato e paisagem: nada se corta, não há rolagem horizontal da página.
2. [ ] Botão **Menu** abre e fecha a navegação; na paisagem o menu rola por dentro.
3. [ ] Alvos de toque confortáveis (chips, ações das tabelas, caixas de marcar).
4. [ ] Tabelas do admin viram cartões; o formulário usa teclado numérico no ano e na duração.
5. [ ] Campo de busca não dá zoom automático ao focar (iPhone).
6. [ ] Com entalhe/barra de gestos: topo e rodapé não ficam atrás do entalhe.
7. [ ] **Enviar arquivo** abre a galeria/câmera e envia a foto escolhida.
8. [ ] Zoom do navegador em 200% e fonte do sistema aumentada continuam utilizáveis.

### Onde registrar

| Aparelho / navegador | Versão | Data | Quem | Visitante | Admin | Toque | Observações |
|---|---|---|---|---|---|---|---|
| Chrome (Windows ou Linux) | | | | | | n/a | |
| Edge (Windows) | | | | | | n/a | |
| Firefox | | | | | | n/a | |
| Safari (macOS) | | | | | | n/a | |
| Android real (Chrome) | | | | | | | |
| iPhone real (Safari) | | | | | | | |
| iPad real (Safari) | | | | | | | |

Marque cada coluna com ✔ ou descreva o defeito (tela, passo, o que aconteceu).

## 3. Como repetir a parte automática

O script de tamanhos e perfis não faz parte do repositório (decisão da Fase 13: sem
dependência nova no frontend). Para refazer:

```bash
# 1) ambiente isolado, sem tocar no seu banco (ajuste a senha)
docker compose stop
cat > teste.override.yml <<'EOF'
services:
  app:
    environment:
      ADMIN_EMAIL: playwright@teste.local
      ADMIN_SENHA: teste-playwright-2026
      JWT_SECRET: troque-por-um-valor-longo-e-aleatorio-de-48-bytes-ou-mais
      CINEGUIA_SEED_DEMO: "true"
      COOKIE_SECURE: "false"
EOF
docker compose -p cineguia-teste -f docker-compose.yml -f teste.override.yml up -d --build

# 2) Playwright em uma pasta de fora do projeto
mkdir /tmp/pw && cd /tmp/pw && npm init -y && npm i @playwright/test
npx playwright install chromium firefox webkit
sudo npx playwright install-deps webkit        # só Linux; instala as bibliotecas do WebKit

# 3) para cada navegador (chromium, firefox, webkit) e para os perfis de toque
#    (iPhone 15, Pixel 7, iPad gen 7, retrato e paisagem), abrir as 14 telas nos 10 tamanhos
#    e conferir document.documentElement.scrollWidth <= clientWidth

# 4) desmontar só o projeto de teste e religar o seu
docker compose -p cineguia-teste -f docker-compose.yml -f teste.override.yml down -v
docker compose start
```

As telas verificadas: `/`, `/filmes`, `/filmes/1`, `/generos`, `/generos/1`, `/sobre`, uma
rota inexistente, `/admin/login`, `/admin`, `/admin/filmes`, `/admin/filmes/novo`,
`/admin/filmes/1/editar`, `/admin/generos` e `/admin/classificacoes`.
