import { http, HttpResponse } from 'msw'
import { setupServer } from 'msw/node'
import type { Admin, Pagina } from '../api/tipos'
import * as dados from './dados'

/** Quem está logado nos testes: `null` = visitante (a API responde 401 em `/api/auth/me`). */
export const estado: { sessao: Admin | null } = { sessao: null }

export const problema = (status: number, titulo: string, detalhe: string, extra: object = {}) =>
  HttpResponse.json({ status, title: titulo, detail: detalhe, ...extra }, { status, headers: { 'Content-Type': 'application/problem+json' } })

const semAcento = (t: string) => t.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()

export const handlers = [
  http.get('*/api/auth/me', () => estado.sessao ? HttpResponse.json(estado.sessao) : problema(401, 'Não autenticado', 'Faça login.')),
  http.get('*/api/generos', () => HttpResponse.json(dados.generos)),
  http.get('*/api/classificacoes', () => HttpResponse.json(dados.classificacoes)),
  http.get('*/api/filmes', ({ request }) => {
    const u = new URL(request.url).searchParams
    const q = semAcento(u.get('q') ?? '')
    const genero = Number(u.get('genero')) || null
    const classif = Number(u.get('classificacao')) || null
    const itens = dados.filmes
      .filter((f) => !q || semAcento(f.titulo).includes(q))
      .filter((f) => !genero || f.generos.some((g) => g.id === genero))
      .filter((f) => !classif || f.classificacao.id === classif)
    const pagina: Pagina<(typeof itens)[number]> = { itens, pagina: 0, tamanho: 8, totalItens: itens.length, totalPaginas: 1 }
    return HttpResponse.json(pagina)
  }),
  http.get('*/api/filmes/:id/relacionados', () => HttpResponse.json([])),
  http.get('*/api/filmes/:id', ({ params }) => HttpResponse.json(dados.detalhe(Number(params.id)))),
  http.get('*/api/admin/painel', () => HttpResponse.json({
    filmes: 3, filmesNoMes: 0, generos: 3, generosSemFilme: 0, classificacoes: 2, administradores: 1, recentes: [],
  })),
  http.get('*/api/admin/filmes/:id', ({ params }) => HttpResponse.json(dados.formulario(Number(params.id)))),
  http.post('*/api/admin/filmes', () => HttpResponse.json(dados.formulario(1), { status: 201 })),
  http.post('*/api/admin/capas', () => HttpResponse.json({ url: '/uploads/11111111-1111-1111-1111-111111111111.png' }, { status: 201 })),
  http.delete('*/api/admin/filmes/:id', () => new HttpResponse(null, { status: 204 })),
]

export const servidor = setupServer(...handlers)
