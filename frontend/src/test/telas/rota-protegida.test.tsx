import { screen, waitFor } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { admin } from '../dados'
import { renderizar } from '../renderizar'
import { estado } from '../servidor'

describe('Rota protegida', () => {
  it('sem sessão, leva ao login guardando para onde voltar', async () => {
    renderizar('/admin/filmes?p=2')
    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument()
    expect(screen.getByTestId('rota')).toHaveTextContent('/admin/login?volta=%2Fadmin%2Ffilmes%3Fp%3D2')
  })

  it('com sessão, abre a tela do admin', async () => {
    estado.sessao = admin
    renderizar('/admin/filmes')
    expect(await screen.findByRole('heading', { name: 'Filmes', level: 1 })).toBeInTheDocument()
    await waitFor(() => expect(screen.getByTestId('rota')).toHaveTextContent(/^\/admin\/filmes$/))
  })
})
