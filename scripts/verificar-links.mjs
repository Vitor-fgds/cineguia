#!/usr/bin/env node
// Confere se os links "Assistir agora" dos filmes de demonstração respondem.
// Uso: node scripts/verificar-links.mjs
// 200 = ok. 404 = slug errado no JustWatch: procure o filme em justwatch.com/br e corrija
// docs/banco/filmes-demo.json e docs/banco/03_demo.sql. 403/429 = o site bloqueou o robô:
// abra o link no navegador para conferir.

import { readFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const filmes = JSON.parse(await readFile(path.join(raiz, 'docs', 'banco', 'filmes-demo.json'), 'utf8'));
let problemas = 0;

for (const f of filmes) {
  let status;
  try {
    const r = await fetch(f.linkStreaming, {
      redirect: 'follow',
      headers: { 'User-Agent': 'Mozilla/5.0 (CineGuia verificador de links)', 'Accept-Language': 'pt-BR' },
    });
    status = r.status;
  } catch (e) {
    status = `erro: ${e.message}`;
  }
  if (status !== 200) problemas++;
  console.log(`${status === 200 ? 'ok ' : '!! '} ${String(status).padEnd(4)} ${f.titulo} -> ${f.linkStreaming}`);
}

process.exit(problemas ? 1 : 0);
