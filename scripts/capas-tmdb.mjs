#!/usr/bin/env node
// Baixa as capas dos filmes de demonstração do TMDB para frontend/public/capas/<slug>.jpg
// (500 x 750 px, proporção 2:3), preferindo o pôster em português.
//
// Uso (Node 18+, qualquer sistema):
//   TMDB_TOKEN="<token de leitura da API v4>" node scripts/capas-tmdb.mjs
//   PowerShell:  $env:TMDB_TOKEN="<token>"; node scripts/capas-tmdb.mjs
// O token é gratuito: crie uma conta em themoviedb.org → Configurações → API.
// Opções: --forcar  (baixa de novo mesmo se o arquivo já existir)

import { readFile, writeFile, mkdir, access } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const token = process.env.TMDB_TOKEN;
const forcar = process.argv.includes('--forcar');
const destino = path.join(raiz, 'frontend', 'public', 'capas');

if (!token) {
  console.error('Defina TMDB_TOKEN com o "Token de leitura da API" do TMDB. Veja docs/CAPAS_E_LINKS.md.');
  process.exit(1);
}

const filmes = JSON.parse(await readFile(path.join(raiz, 'docs', 'banco', 'filmes-demo.json'), 'utf8'));
await mkdir(destino, { recursive: true });

const api = async (rota) => {
  const r = await fetch(`https://api.themoviedb.org/3${rota}`, {
    headers: { Authorization: `Bearer ${token}`, Accept: 'application/json' },
  });
  if (!r.ok) throw new Error(`TMDB respondeu ${r.status} em ${rota}`);
  return r.json();
};

const existe = (f) => access(f).then(() => true, () => false);
let falhas = 0;

for (const f of filmes) {
  const arquivo = path.join(destino, path.basename(f.imagemUrl));
  if (!forcar && (await existe(arquivo))) {
    console.log(`= ${f.titulo}: já existe`);
    continue;
  }
  try {
    const img = await api(`/movie/${f.tmdbId}/images?include_image_language=pt,en,null`);
    const posters = img.posters ?? [];
    const escolhido =
      posters.find((p) => p.iso_639_1 === 'pt') ?? posters.find((p) => p.iso_639_1 === 'en') ?? posters[0];
    const caminho = escolhido?.file_path ?? (await api(`/movie/${f.tmdbId}?language=pt-BR`)).poster_path;
    if (!caminho) throw new Error('sem pôster no TMDB');
    const r = await fetch(`https://image.tmdb.org/t/p/w500${caminho}`);
    if (!r.ok) throw new Error(`download ${r.status}`);
    await writeFile(arquivo, Buffer.from(await r.arrayBuffer()));
    console.log(`+ ${f.titulo}: ${path.relative(raiz, arquivo)}`);
  } catch (e) {
    falhas++;
    console.error(`! ${f.titulo}: ${e.message}`);
  }
}

console.log(falhas ? `\n${falhas} capa(s) falharam. Baixe-as à mão (docs/CAPAS_E_LINKS.md).` : '\nTodas as capas prontas.');
process.exit(falhas ? 1 : 0);
