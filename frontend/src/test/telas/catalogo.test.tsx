import { screen, waitFor, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { renderizar } from '../renderizar'

const rota = () => screen.getByTestId('rota').textContent
/** Títulos dos cartões na grade (o título também aparece, escondido, dentro da capa). */
const titulos = () => Array.from(document.querySelectorAll('.card-filme__titulo')).map((t) => t.textContent)

describe('Catálogo', () => {
  it('lista os filmes e a busca por título vai para a URL e filtra a lista', async () => {
    const { user } = renderizar('/filmes')
    await waitFor(() => expect(titulos()).toEqual(['Interestelar', 'A Viagem de Chihiro', 'Ainda Estou Aqui']))

    await user.type(screen.getByLabelText('Buscar por título'), 'chihiro')

    await waitFor(() => expect(rota()).toBe('/filmes?q=chihiro'))
    await waitFor(() => expect(titulos()).toEqual(['A Viagem de Chihiro']))
    expect(screen.getByText('1 filme encontrado')).toBeInTheDocument()
  })

  it('gênero e classificação combinam, aparecem como filtros ativos e saem pelo chip', async () => {
    const { user } = renderizar('/filmes')
    await waitFor(() => expect(titulos()).toHaveLength(3))

    await user.selectOptions(screen.getByLabelText('Gênero'), 'Drama')
    await waitFor(() => expect(rota()).toBe('/filmes?g=1'))
    await waitFor(() => expect(titulos()).toEqual(['Interestelar', 'Ainda Estou Aqui']))

    await user.selectOptions(screen.getByLabelText('Classificação'), '14')
    await waitFor(() => expect(rota()).toBe('/filmes?g=1&c=2'))
    await waitFor(() => expect(titulos()).toEqual(['Interestelar', 'Ainda Estou Aqui']))

    await user.click(screen.getByRole('button', { name: 'Remover filtro Gênero: Drama' }))
    await waitFor(() => expect(rota()).toBe('/filmes?c=2'))
  })

  it('abre já filtrado quando a URL traz os filtros e mostra o estado vazio sem resultados', async () => {
    const { user } = renderizar('/filmes?q=zzz')
    expect(await screen.findByRole('heading', { name: 'Nenhum filme encontrado.' })).toBeInTheDocument()
    expect(screen.getByLabelText('Buscar por título')).toHaveValue('zzz')

    await user.click(within(screen.getByRole('main')).getAllByRole('button', { name: 'Limpar filtros' })[0]!)
    await waitFor(() => expect(rota()).toBe('/filmes'))
    await waitFor(() => expect(titulos()).toHaveLength(3))
  })
})
