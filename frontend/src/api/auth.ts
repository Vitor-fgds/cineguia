import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, ErroApi } from './cliente'
import type { Admin } from './tipos'

export const CHAVE_SESSAO = ['sessao'] as const

/** Quem está logado: `Admin`, ou `null` sem sessão (o cookie é HttpOnly; só `/api/auth/me` sabe). */
export function useSessao() {
  return useQuery({
    queryKey: CHAVE_SESSAO,
    queryFn: async (): Promise<Admin | null> => {
      try {
        return await api.get<Admin>('/api/auth/me')
      } catch (e) {
        if (e instanceof ErroApi && e.status === 401) return null
        throw e
      }
    },
    retry: false,
  })
}

export function useEntrar() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (dados: { email: string, senha: string }) => api.post<Admin>('/api/auth/login', dados),
    onSuccess: (admin) => qc.setQueryData(CHAVE_SESSAO, admin),
  })
}

export function useSair() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: () => api.post<void>('/api/auth/logout'),
    onSuccess: () => {
      qc.clear()
      qc.setQueryData(CHAVE_SESSAO, null)
    },
  })
}
