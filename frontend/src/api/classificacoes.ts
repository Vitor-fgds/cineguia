import { useQuery } from '@tanstack/react-query'
import { api } from './cliente'
import type { Classificacao } from './tipos'

export const useClassificacoes = () =>
  useQuery({ queryKey: ['classificacoes'], queryFn: () => api.get<Classificacao[]>('/api/classificacoes') })
