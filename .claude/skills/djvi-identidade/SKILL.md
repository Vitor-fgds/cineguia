---
name: djvi-identidade
description: Identidade visual DJVI aplicada ao CineGuia. Use SEMPRE que criar ou alterar qualquer tela, componente, CSS, ícone, favicon, texto de interface ou imagem no diretório frontend/, e ao revisar se uma tela segue o protótipo.
---

# Identidade visual DJVI no CineGuia

A fonte da verdade é o protótipo aprovado `docs/prototipo/cineguia-prototipo.html`
(design system "djvi" + 11 telas). O React deve ficar **visualmente idêntico** a ele.
Não invente cores, fontes, sombras, raios ou componentes. Se algo não existir no
protótipo, componha com as peças existentes e pergunte antes de criar uma nova.

## Mapa do protótipo (leia só o trecho necessário)

| Trecho | Linhas |
|---|---|
| Tokens (`:root`, `.escuro`), tipografia, utilitários | 12–51 |
| Componentes: `.btn*`, `.campo`, `.controle`, `.selecao`, `.marcar`, `.etiqueta`, `.selo-texto`, `.cartao`, `.chip`, `.segmentos` | 53–99 |
| Cabeçalho público e menu | 101–125 |
| Capas geométricas (`.poster`) e selos | 127–136 |
| Cartão de filme e nota | 138–156 |
| Início, cabeçalho de página, catálogo, detalhe, gênero, rodapé, login | 158–253 |
| Aviso (toast) e diálogo | 255–265 |
| Administração (menu, tabelas, formulários, medidores) | 267–340 |
| Utilitários JS: `fmtNota`, `fmtDur`, `plural`, `norm` | 364–371 |
| Cores da classificação (`corClassif`) e paleta/capas geométricas (`PAL`, `CAPAS`, `capa()`) | 490–528 |
| Cartão de filme, avisos, diálogo | 529–578 |
| Cabeçalho público, logo DJVI, rodapé | 654–688 |
| Telas: Início 695 · Catálogo 764 · Filme 851 · Gênero 905 · Sobre 940 · 404 1005 · Login 1015 | |
| Admin: layout 1074 · Painel 1096 · Filmes 1149 · Formulário 1216 · Gêneros 1361 · Classificações 1419 | |

Exemplo: `sed -n '764,848p' docs/prototipo/cineguia-prototipo.html` para o catálogo.

## Como portar o CSS para o React

1. `frontend/src/styles/tokens.css`: Tailwind v4 com **só** os tokens da marca.
   ```css
   @import "tailwindcss";
   @theme {
     --color-*: initial;            /* apaga a paleta padrão: só existem as cores da marca */
     --color-surface: #f3f5f4; --color-surface-raised: #ffffff;
     --color-ink: #11242f; --color-ink-muted: #52616b; --color-line: #dde2e0;
     --color-accent: #e3a21a; --color-ambar-suave: #fbf1dc; --color-petroleo: #2c5566;
     --color-petroleo-escuro: #1c3a49; --color-salvia: #c9d6d3;
     --color-positive: #1d6b47; --color-negative: #a62e1f;
     --font-display: "Jost", "Futura", "Century Gothic", system-ui, sans-serif;
     --font-sans: "Hanken Grotesk", system-ui, "Segoe UI", sans-serif;
     --font-mono: "IBM Plex Mono", ui-monospace, Menlo, Consolas, monospace;
     --radius-*: initial; --radius-sm: 2px; --radius-md: 4px;
     --shadow-*: initial;           /* a marca não usa sombra */
   }
   ```
2. `frontend/src/styles/componentes.css`: copie as regras do protótipo (linhas 12–342)
   dentro de `@layer components`, **mantendo os nomes das classes** (`.btn--secundario`,
   `.card-filme`, `.tabela--cartoes`...). Mantenha `:root` e `.escuro` com as variáveis
   `--surface`, `--ink`... do protótipo: os componentes dependem delas.
3. Utilitários Tailwind servem só para layout pontual (`flex`, `gap-4`, `grid`). Cor, fonte e
   forma vêm dos componentes ou dos tokens acima.
4. Fontes pelo Google Fonts no `index.html`, exatamente como no protótipo (linhas 8–10).
5. Favicon: `docs/design/cineguia-favicon.svg` → `frontend/public/favicon.svg`.
   Logo DJVI no rodapé: `docs/design/djvi-logo-reversa.svg` (fundo escuro).

## Regras da marca (do design system "djvi")

- **Cor**: fundo `surface`; cartões e formulários `surface-raised`; texto `ink`, secundário
  `ink-muted`. Botão principal `brand` com texto `on-brand`. Âmbar (`accent`) só como
  **forma** (quadrados, marcadores, botão secundário "Assistir agora"); nunca como texto,
  ícone ou borda sobre fundo claro. Linhas de 1 px em `line`; borda de campo em `ink-muted`.
- Sucesso `positive` e erro `negative`, **sempre com palavra** ("Sucesso", "Erro: ..."),
  nunca só a cor.
- **Sem** gradiente, sombra, transparência decorativa, emoji ou ícone de biblioteca. Ícones
  são formas geométricas em CSS (círculo, quadrado, triângulo, meia-lua), como no protótipo.
- **Tipografia**: títulos em Jost 500 (`display-xl`, `display-lg`, `heading`, `subheading`);
  texto em Hanken Grotesk; rótulos curtos em IBM Plex Mono caixa alta (`.t-label`), com o
  quadrado âmbar (`.rotulo`). Linhas de texto com no máximo ~65 caracteres.
- **Forma**: cantos retos (`radius 0`) em cartões, imagens e botões; `2px` só em campos e
  etiquetas; chips são pílulas. Assinatura visual: **um canto arredondado grande** em blocos
  de destaque (`border-radius: 0 0 0 40px`, `0 0 120px 0`) e círculos/quadrados decorativos
  com `aria-hidden="true"`.
- **Seções escuras** (topo, hero, detalhe, rodapé, login) usam a classe `.escuro`.
- **Foco**: anel sólido de 2 px em `focus`, afastado 2 px. Nunca remova `outline`.
- **Movimento**: só `translateY(-3px)` em hover e transições de 120 ms; respeite
  `prefers-reduced-motion`.
- **Classificação indicativa**: cores oficiais do `corClassif` (L verde, 10 azul, 12 amarelo,
  14 laranja, 16 vermelho, 18 preto), sempre com texto para leitor de tela.
- **Capas**: imagem real por cima da capa geométrica (`capa()`); se a imagem falhar, a capa
  geométrica com o título continua visível. Proporção 2:3, `loading="lazy"`.

## Tom de voz

Português claro, falando com "você". Frases curtas, voz ativa, sem exclamação, sem emoji,
sem jargão. Botões dizem a ação ("Buscar filmes", "Salvar alterações", "Sim, excluir").
Erros dizem o que fazer ("Use um ano entre 1888 e 2027."). Copie os textos do protótipo.

## Checklist antes de concluir uma tela

- [ ] Abri a tela do protótipo e a do React lado a lado em 390 px e 1440 px (protótipo em
      `npx -y serve docs/prototipo -l 47050`): mesma estrutura,
      cores, fontes, espaçamentos, formas decorativas e textos.
- [ ] Nenhuma cor/fonte fora dos tokens (`grep -rnE "#[0-9a-fA-F]{3,6}" frontend/src` só em
      `styles/` e na paleta das capas).
- [ ] Sem sombra, gradiente, emoji ou ícone de biblioteca.
- [ ] Foco visível, `aria-*` iguais aos do protótipo, contraste AA.
- [ ] Sem rolagem horizontal de 320 a 2560 px, em retrato e paisagem (larguras do `CLAUDE.md`).
- [ ] Alvos de toque ≥ 44 px (única divergência permitida do protótipo) e hover só com
      `@media (hover: hover)`.
