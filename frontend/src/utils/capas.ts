import type { Referencia } from '../api/tipos'
import { norm } from './formatar'

/** Paleta e capas geométricas portadas do protótipo (linhas 490–528). */
export const PAL = {
  INK: '#11242f', PE: '#1c3a49', P: '#2c5566', A: '#e3a21a',
  AS: '#fbf1dc', S: '#c9d6d3', N: '#f3f5f4',
} as const
type Cor = keyof typeof PAL

/** [fundo, círculo, quadrado, texto, círculo x, y, largura, raio, quadrado x, y] */
export type Composicao = readonly [Cor, Cor, Cor, Cor, string, string, string, string, string, string]

export const CAPAS: readonly Composicao[] = [
  ['INK', 'A', 'N', 'N', '20%', '12%', '60%', '50%', '72%', '8%'], ['S', 'INK', 'A', 'INK', '-10%', '18%', '70%', '0', '70%', '10%'],
  ['AS', 'P', 'INK', 'INK', '30%', '-15%', '80%', '50%', '12%', '52%'], ['A', 'INK', 'N', 'INK', '40%', '16%', '70%', '50% 50% 0 0', '10%', '10%'],
  ['N', 'A', 'P', 'INK', '-20%', '30%', '75%', '50%', '68%', '12%'], ['PE', 'S', 'A', 'N', '25%', '10%', '55%', '0', '70%', '46%'],
  ['P', 'AS', 'A', 'N', '15%', '12%', '70%', '50%', '62%', '56%'], ['A', 'PE', 'AS', 'INK', '20%', '40%', '90%', '50% 50% 0 0', '12%', '14%'],
  ['S', 'AS', 'INK', 'INK', '40%', '8%', '56%', '50%', '14%', '40%'], ['AS', 'A', 'P', 'INK', '10%', '16%', '45%', '50%', '58%', '34%'],
  ['INK', 'P', 'A', 'N', '-15%', '-10%', '90%', '50%', '74%', '40%'], ['N', 'S', 'INK', 'INK', '35%', '20%', '60%', '0', '10%', '12%'],
  ['PE', 'A', 'N', 'N', '20%', '20%', '60%', '0 0 50% 50%', '74%', '8%'], ['S', 'PE', 'A', 'INK', '22%', '12%', '56%', '50%', '16%', '12%'],
  ['P', 'S', 'A', 'N', '-25%', '14%', '80%', '50%', '70%', '10%'], ['A', 'N', 'INK', 'INK', '30%', '12%', '50%', '0', '16%', '46%'],
]

/** Composição da capa geométrica de um filme (varia pelo id, como no protótipo). */
export function composicaoDaCapa(id: number | undefined): Composicao {
  return CAPAS[(((id ?? 1) - 1) % CAPAS.length + CAPAS.length) % CAPAS.length] as Composicao
}

export interface CorClassificacao { rot: string, bg: string, fg: string }

/** Cores oficiais da classificação indicativa: L verde, 10 azul, 12 amarelo, 14 laranja, 16 vermelho, 18 preto. */
export function corClassif(c: Pick<Referencia, 'nome'> | null | undefined): CorClassificacao {
  if (!c) return { rot: '?', bg: '#52616b', fg: '#fff' }
  const nome = norm(c.nome)
  if (nome.startsWith('livre') || nome === 'l') return { rot: 'L', bg: '#0f7a3d', fg: '#fff' }
  const n = (c.nome.match(/\d+/) ?? [])[0]
  const mapa: Record<string, [string, string]> = {
    '10': ['#0e5fa3', '#fff'], '12': ['#f2c811', '#11242f'], '14': ['#e8731c', '#11242f'],
    '16': ['#c8201f', '#fff'], '18': ['#111111', '#fff'],
  }
  const cor = n ? mapa[n] : undefined
  if (n && cor) return { rot: n, bg: cor[0], fg: cor[1] }
  return { rot: n ?? c.nome.charAt(0).toUpperCase(), bg: '#52616b', fg: '#fff' }
}

/**
 * Defesa extra contra `javascript:` em href/src: só `http(s)://` ou caminho local `/…`.
 * Devolve `undefined` quando a URL não é aceita.
 */
export function urlSegura(url: string | null | undefined): string | undefined {
  if (!url) return undefined
  return /^(https?:\/\/|\/(?!\/))/i.test(url) ? url : undefined
}
