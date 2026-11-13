import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import App from '../App'
import { Avisos } from '../componentes/Avisos'
import { Sonda } from './Sonda'

/** Monta o app inteiro (rotas, avisos, cache novo) começando em `rota`. */
export function renderizar(rota: string) {
  const cliente = new QueryClient({ defaultOptions: { queries: { retry: false, gcTime: 0 }, mutations: { retry: false } } })
  const user = userEvent.setup({ applyAccept: false })
  render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter initialEntries={[rota]}>
        <Avisos><App /></Avisos>
        <Sonda />
      </MemoryRouter>
    </QueryClientProvider>,
  )
  return { user }
}
