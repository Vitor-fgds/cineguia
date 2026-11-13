# Capas e links dos filmes de demonstração

O seed tem **10 filmes** (`docs/banco/filmes-demo.json`): o bastante para mostrar busca,
todos os filtros, duas páginas no catálogo (8 por página), gêneros vazios que podem ser
excluídos (Documentário, Faroeste, Musical) e gêneros em uso que não podem (Drama).

## Onde colocar as capas

```
frontend/public/capas/<arquivo>.jpg      →  servida em  /capas/<arquivo>.jpg
```

| Item | Valor |
|---|---|
| Formato | JPG (ou WebP, trocando a extensão no seed) |
| Dimensão | **500 × 750 px** (proporção 2:3, a mesma do `.poster` do protótipo) |
| Peso | até 150 KB cada (qualidade ~80%) — ajuda a meta de 3 s (RNF04) |
| Nome | exatamente o da coluna "Arquivo" abaixo |

Enquanto o arquivo não existir, o site mostra a **capa geométrica** do protótipo com o título
do filme. Nada quebra.

Por que arquivos locais e não links diretos para as imagens: o site fica rápido, funciona
sem depender de servidor de terceiros, passa na política de segurança (CSP) e não "pega
emprestada" a banda do TMDB. Filmes cadastrados depois pelo painel podem usar URL externa.

## Jeito automático (recomendado)

1. Crie uma conta gratuita em themoviedb.org.
2. Em **Configurações → API**, peça a chave (uso pessoal/educacional) e copie o
   **Token de leitura da API**.
3. Na raiz do projeto:
   ```bash
   TMDB_TOKEN="cole-o-token" node scripts/capas-tmdb.mjs
   ```
   ```powershell
   $env:TMDB_TOKEN="cole-o-token"; node scripts/capas-tmdb.mjs
   ```
   Você deve ver `+ Interestelar: frontend/public/capas/interestelar.jpg` para os 10 filmes.
   O script prefere o pôster em português e baixa no tamanho `w500` (500 × 750).

O token não vai para o Git: ele só existe no seu terminal.

## Jeito manual

Para cada linha da tabela: abra o link do TMDB, escolha um pôster (filtre por idioma
"Português" se houver), baixe, redimensione para 500 × 750 px (Squoosh, GIMP ou o editor
de fotos do sistema) e salve com o nome da coluna "Arquivo".

| # | Filme | Arquivo | Capa (TMDB) | "Assistir agora" |
|---|---|---|---|---|
| 1 | Interestelar (2014) | `interestelar.jpg` | [TMDB 157336](https://www.themoviedb.org/movie/157336/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/interestelar) · confirmar na Fase 1 |
| 2 | A Viagem de Chihiro (2001) | `a-viagem-de-chihiro.jpg` | [TMDB 129](https://www.themoviedb.org/movie/129/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/a-viagem-de-chihiro) · confirmar na Fase 1 |
| 3 | Central do Brasil (1998) | `central-do-brasil.jpg` | [TMDB 666](https://www.themoviedb.org/movie/666/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/central-do-brasil) · confirmar na Fase 1 |
| 4 | Cidade de Deus (2002) | `cidade-de-deus.jpg` | [TMDB 598](https://www.themoviedb.org/movie/598/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/cidade-de-deus) · confirmar na Fase 1 |
| 5 | O Auto da Compadecida (2000) | `o-auto-da-compadecida.jpg` | [TMDB 40096](https://www.themoviedb.org/movie/40096/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/o-auto-da-compadecida) · verificado |
| 6 | Parasita (2019) | `parasita.jpg` | [TMDB 496243](https://www.themoviedb.org/movie/496243/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/parasita) · confirmar na Fase 1 |
| 7 | Divertida Mente (2015) | `divertida-mente.jpg` | [TMDB 150540](https://www.themoviedb.org/movie/150540/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/divertida-mente) · confirmar na Fase 1 |
| 8 | Casablanca (1942) | `casablanca.jpg` | [TMDB 289](https://www.themoviedb.org/movie/289/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/casablanca) · confirmar na Fase 1 |
| 9 | Ainda Estou Aqui (2024) | `ainda-estou-aqui.jpg` | [TMDB 1000837](https://www.themoviedb.org/movie/1000837/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/ainda-estou-aqui) · confirmar na Fase 1 |
| 10 | O Iluminado (1980) | `o-iluminado.jpg` | [TMDB 694](https://www.themoviedb.org/movie/694/images/posters) | [JustWatch BR](https://www.justwatch.com/br/filme/o-iluminado) · confirmar na Fase 1 |

## Links "Assistir agora"

O botão leva à página do filme no **JustWatch Brasil**, que mostra em qual streaming o filme
está **hoje** (Netflix, Prime Video, Globoplay...). Os catálogos das plataformas mudam todo
mês; um link direto para uma plataforma quebraria logo. O administrador pode trocar por um
link direto (por exemplo, a página do filme na Netflix) em "Editar filme".

- **verificado**: conferido em 12/11/2026.
- **confirmar na Fase 1**: o endereço segue o padrão do JustWatch; o Claude Code roda
  `node scripts/verificar-links.mjs` e corrige o que não responder 200.

Créditos: capas e dados de referência do TMDB. *This product uses the TMDB API but is not
endorsed or certified by TMDB.*
