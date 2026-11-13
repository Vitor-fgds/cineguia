import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './cliente'
import type { Classificacao, FilmeFormulario, FilmeRequest, Genero, Painel } from './tipos'

export const usePainel = () => useQuery({ queryKey: ['painel'], queryFn: () => api.get<Painel>('/api/admin/painel') })

export const useFilmeFormulario = (id: number | undefined) =>
  useQuery({
    queryKey: ['filme-form', id],
    queryFn: () => api.get<FilmeFormulario>(`/api/admin/filmes/${id}`),
    enabled: id !== undefined,
    retry: false,
    gcTime: 0, // o formulário sempre parte dos dados atuais do servidor
  })

/** Qualquer mudança no catálogo invalida as listas, o detalhe e o painel. */
function useInvalidar() {
  const qc = useQueryClient()
  return () => Promise.all(
    ['filmes', 'filme', 'filme-form', 'generos', 'genero', 'classificacoes', 'painel']
      .map((k) => qc.invalidateQueries({ queryKey: [k] })),
  )
}

export function useSalvarFilme(id?: number) {
  const invalidar = useInvalidar()
  return useMutation({
    mutationFn: (dados: FilmeRequest) => id === undefined
      ? api.post<FilmeFormulario>('/api/admin/filmes', dados)
      : api.put<FilmeFormulario>(`/api/admin/filmes/${id}`, dados),
    onSuccess: invalidar,
  })
}

export function useExcluirFilme() {
  const invalidar = useInvalidar()
  return useMutation({ mutationFn: (id: number) => api.delete(`/api/admin/filmes/${id}`), onSuccess: invalidar })
}

export function useSalvarGenero() {
  const invalidar = useInvalidar()
  return useMutation({
    mutationFn: ({ id, nome }: { id?: number, nome: string }) => id === undefined
      ? api.post<Genero>('/api/admin/generos', { nome })
      : api.put<Genero>(`/api/admin/generos/${id}`, { nome }),
    onSuccess: invalidar,
  })
}

export function useExcluirGenero() {
  const invalidar = useInvalidar()
  return useMutation({ mutationFn: (id: number) => api.delete(`/api/admin/generos/${id}`), onSuccess: invalidar })
}

export function useSalvarClassificacao() {
  const invalidar = useInvalidar()
  return useMutation({
    mutationFn: ({ id, nome, descricao }: { id?: number, nome: string, descricao: string }) => id === undefined
      ? api.post<Classificacao>('/api/admin/classificacoes', { nome, descricao })
      : api.put<Classificacao>(`/api/admin/classificacoes/${id}`, { nome, descricao }),
    onSuccess: invalidar,
  })
}

export function useExcluirClassificacao() {
  const invalidar = useInvalidar()
  return useMutation({ mutationFn: (id: number) => api.delete(`/api/admin/classificacoes/${id}`), onSuccess: invalidar })
}

/** Envia a capa (multipart) e devolve o endereço `/uploads/<uuid>.<ext>` para o campo da capa. */
export function useEnviarCapa() {
  return useMutation({
    mutationFn: (arquivo: File) => {
      const corpo = new FormData()
      corpo.append('arquivo', arquivo)
      return api.post<{ url: string }>('/api/admin/capas', corpo)
    },
  })
}
