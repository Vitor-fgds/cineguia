import { screen, waitFor } from '@testing-library/react'
import { http } from 'msw'
import { describe, expect, it } from 'vitest'
import { admin } from '../dados'
import { renderizar } from '../renderizar'
import { estado, servidor } from '../servidor'
import { HttpResponse } from 'msw'

describe('Exclusão de filme (RN07)', () => {
  function observarExclusoes() {
    const excluidos: string[] = []
    servidor.use(http.delete('*/api/admin/filmes/:id', ({ params }) => {
      excluidos.push(String(params.id))
      return new HttpResponse(null, { status: 204 })
    }))
    return excluidos
  }

  it('abre o diálogo com o foco dentro e Esc fecha sem excluir, devolvendo o foco', async () => {
    estado.sessao = admin
    const excluidos = observarExclusoes()
    const { user } = renderizar('/admin/filmes')

    const botao = await screen.findByRole('button', { name: /^Excluir\s*Interestelar$/ })
    await user.click(botao)

    const dialogo = await screen.findByRole('dialog', { name: 'Excluir filme?' })
    expect(dialogo).toHaveTextContent('Interestelar')
    expect(screen.getByRole('button', { name: 'Sim, excluir' })).toHaveFocus()

    await user.keyboard('{Escape}')
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument())
    expect(botao).toHaveFocus()
    expect(excluidos).toEqual([])
  })

  it('Cancelar não exclui; "Sim, excluir" exclui e avisa', async () => {
    estado.sessao = admin
    const excluidos = observarExclusoes()
    const { user } = renderizar('/admin/filmes')

    await user.click(await screen.findByRole('button', { name: /^Excluir\s*Interestelar$/ }))
    await user.click(await screen.findByRole('button', { name: 'Cancelar' }))
    expect(excluidos).toEqual([])

    await user.click(screen.getByRole('button', { name: /^Excluir\s*Interestelar$/ }))
    await user.click(await screen.findByRole('button', { name: 'Sim, excluir' }))
    await waitFor(() => expect(excluidos).toEqual(['1']))
    expect(await screen.findByText('O filme “Interestelar” foi excluído.')).toBeInTheDocument()
  })
})
