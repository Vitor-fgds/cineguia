import { useQuery } from '@tanstack/react-query'
import { api } from './cliente'
import type { Genero } from './tipos'

export const useGeneros = () => useQuery({ queryKey: ['generos'], queryFn: () => api.get<Genero[]>('/api/generos') })

export const useGenero = (id: number) =>
  useQuery({ queryKey: ['genero', id], queryFn: () => api.get<Genero>(`/api/generos/${id}`) })
