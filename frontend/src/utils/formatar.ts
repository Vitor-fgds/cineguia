/** Utilitários de texto portados do protótipo (cineguia-prototipo.html, linhas 364–371). */

/** Minúsculas e sem acentos: para comparar e buscar texto. */
export function norm(s: unknown): string {
  return String(s ?? '').normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim()
}

/** 8.5 → "8,5". Vazio quando não há nota. */
export function fmtNota(n: number | string | null | undefined): string {
  return n == null || n === '' ? '' : Number(n).toFixed(1).replace('.', ',')
}

/** 125 → "2h 05min"; 45 → "45min". */
export function fmtDur(min: number | null | undefined): string {
  if (!min) return 'Não informada'
  const h = Math.floor(min / 60)
  const m = min % 60
  return (h ? `${h}h ` : '') + String(m).padStart(h ? 2 : 1, '0') + 'min'
}

/** ISO → "13/11/2026 14:05". */
export function fmtData(iso: string): string {
  const d = new Date(iso)
  if (isNaN(d.getTime())) return '—'
  const p = (n: number) => String(n).padStart(2, '0')
  return `${p(d.getDate())}/${p(d.getMonth() + 1)}/${d.getFullYear()} ${p(d.getHours())}:${p(d.getMinutes())}`
}

/** plural(1, 'filme', 'filmes') → "1 filme"; plural(3, …) → "3 filmes". */
export function plural(n: number, um: string, varios: string): string {
  return n === 1 ? `1 ${um}` : `${n} ${varios}`
}

/** Opções de ordenação do catálogo (protótipo, linha 487). */
export const ORDENS: ReadonlyArray<readonly [string, string]> = [
  ['titulo', 'Título (A a Z)'],
  ['ano', 'Ano de lançamento (mais recente)'],
  ['nota', 'Nota (maior primeiro)'],
]

/** Domínio de um link, sem "www.": "https://www.netflix.com/x" → "netflix.com". */
export function dominioDe(url: string): string {
  try {
    return new URL(url).hostname.replace(/^www\./, '')
  } catch {
    return ''
  }
}
