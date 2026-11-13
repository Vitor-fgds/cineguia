import { keepPreviousData, type QueryClient, queryOptions, useQuery } from '@tanstack/react-query'
import { api } from './cliente'
import type { FilmeDetalhe, FilmeResumo, Ordem, Pagina } from './tipos'

export interface FiltrosFilmes {
  q?: string
  genero?: number
  classificacao?: number
  ordem?: Ordem
  /** A partir de 1 (a API conta a partir de 0). */
  pagina?: number
  tamanho?: number
}

function listaDe(f: FiltrosFilmes): string {
  const p = new URLSearchParams()
  if (f.q) p.set('q', f.q)
  if (f.genero) p.set('genero', String(f.genero))
  if (f.classificacao) p.set('classificacao', String(f.classificacao))
  if (f.ordem) p.set('ordem', f.ordem)
  p.set('pagina', String((f.pagina ?? 1) - 1))
  if (f.tamanho) p.set('tamanho', String(f.tamanho))
  return p.toString()
}

export function useFilmes(filtros: FiltrosFilmes) {
  return useQuery({
    queryKey: ['filmes', filtros],
    queryFn: () => api.get<Pagina<FilmeResumo>>(`/api/filmes?${listaDe(filtros)}`),
    placeholderData: keepPreviousData,
  })
}

const filmeQuery = (id: number) => queryOptions({
  queryKey: ['filme', id],
  queryFn: () => api.get<FilmeDetalhe>(`/api/filmes/${id}`),
})

export const useFilme = (id: number) => useQuery(filmeQuery(id))

export function useRelacionados(id: number) {
  return useQuery({
    queryKey: ['filme', id, 'relacionados'],
    queryFn: () => api.get<FilmeResumo[]>(`/api/filmes/${id}/relacionados?limite=4`),
  })
}

export const prefetchFilme = (qc: QueryClient, id: number) => qc.prefetchQuery(filmeQuery(id))
