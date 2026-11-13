import { screen, waitFor } from '@testing-library/react'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { admin } from '../dados'
import { renderizar } from '../renderizar'
import { estado, problema, servidor } from '../servidor'

const URL_CAPA = '/uploads/11111111-1111-1111-1111-111111111111.png'
const arquivo = (nome: string, tipo: string, bytes = 10) => new File([new Uint8Array(bytes)], nome, { type: tipo })

type Usuario = ReturnType<typeof renderizar>['user']

async function abrirFormulario() {
  estado.sessao = admin
  const r = renderizar('/admin/filmes/novo')
  await screen.findByRole('heading', { name: 'Cadastrar filme', level: 1 })
  await screen.findByRole('checkbox', { name: 'Drama' }) // gêneros carregados
  return r
}

/** Preenche tudo, menos a capa. */
async function preencher(user: Usuario) {
  await user.type(screen.getByLabelText(/^Título/), 'Filme de Teste')
  await user.type(screen.getByLabelText(/^Ano de lançamento/), '2020')
  await user.type(screen.getByLabelText(/^Sinopse/), 'Uma sinopse.')
  await user.click(screen.getByRole('checkbox', { name: 'Drama' }))
  await user.selectOptions(screen.getByLabelText(/^Classificação/), 'Livre')
  await user.type(screen.getByLabelText(/^Link de streaming/), 'https://plataforma.com/filme')
}

describe('Formulário de filme: regras RN02 a RN05', () => {
  it('vazio, mostra no resumo e nos campos o que falta (RN02, RN03)', async () => {
    const { user } = await abrirFormulario()
    await user.click(screen.getByRole('button', { name: 'Salvar filme' }))

    const resumo = await screen.findByRole('alert')
    expect(resumo).toHaveTextContent('corrija 7 campos')
    for (const msg of ['Informe o título do filme.', 'Informe o ano de lançamento.', 'Escreva a sinopse.',
      'Envie a imagem da capa ou informe a URL.', 'Escolha ao menos um gênero.', 'Escolha uma classificação.',
      'Informe o link de streaming.']) {
      expect(resumo).toHaveTextContent(msg)
    }
  })

  it('o link precisa começar com http:// ou https:// (RN04) e a capa em modo URL, com https:// ou /uploads/', async () => {
    const { user } = await abrirFormulario()
    await preencher(user)
    await user.clear(screen.getByLabelText(/^Link de streaming/))
    await user.type(screen.getByLabelText(/^Link de streaming/), 'plataforma.com/filme')
    await user.click(screen.getByRole('button', { name: 'Informar URL' }))
    await user.type(screen.getByLabelText('URL da imagem'), 'http://exemplo.com/capa.jpg')
    await user.click(screen.getByRole('button', { name: 'Salvar filme' }))

    const resumo = await screen.findByRole('alert')
    expect(resumo).toHaveTextContent('O link deve começar com http:// ou https://')
    expect(resumo).toHaveTextContent('A capa deve começar com https://, /capas/ ou /uploads/.')
  })

  it('título e ano repetidos (409, RN05) aparecem no campo do título', async () => {
    servidor.use(http.post('*/api/admin/filmes', () =>
      problema(409, 'Conflito', 'Já existe um filme com este título e ano.', { errors: { titulo: 'Já existe um filme com este título e ano.' } })))
    const { user } = await abrirFormulario()
    await preencher(user)
    await user.click(screen.getByRole('button', { name: 'Informar URL' }))
    await user.type(screen.getByLabelText('URL da imagem'), 'https://exemplo.com/capa.jpg')
    await user.click(screen.getByRole('button', { name: 'Salvar filme' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Já existe um filme com este título e ano.')
    expect(screen.getByLabelText(/^Título/)).toHaveAccessibleDescription('Até 150 caracteres. Já existe um filme com este título e ano.')
  })
})

describe('Formulário de filme: envio da capa (RF19)', () => {
  it('recusa tipo que não é JPG, PNG ou WebP e arquivo acima de 2 MB sem chamar a API', async () => {
    let chamadas = 0
    servidor.use(http.post('*/api/admin/capas', () => { chamadas++; return HttpResponse.json({ url: URL_CAPA }, { status: 201 }) }))
    const { user } = await abrirFormulario()
    const campo = screen.getByLabelText(/Clique para escolher a imagem/)

    await user.upload(campo, arquivo('nota.txt', 'text/plain'))
    expect(await screen.findByText('Use uma imagem JPG, PNG ou WebP.')).toBeInTheDocument()

    await user.upload(campo, arquivo('grande.png', 'image/png', 2 * 1024 * 1024 + 1))
    expect(await screen.findByText('A imagem passa de 2 MB. Escolha um arquivo menor.')).toBeInTheDocument()
    expect(chamadas).toBe(0)
  })

  it('traduz as recusas do servidor (415 e 413) para as mesmas mensagens', async () => {
    const { user } = await abrirFormulario()
    const campo = screen.getByLabelText(/Clique para escolher a imagem/)

    servidor.use(http.post('*/api/admin/capas', () => problema(415, 'Tipo de arquivo não aceito', 'qualquer texto')))
    await user.upload(campo, arquivo('falsa.png', 'image/png'))
    expect(await screen.findByText('Use uma imagem JPG, PNG ou WebP.')).toBeInTheDocument()

    servidor.use(http.post('*/api/admin/capas', () => problema(413, 'Arquivo grande demais', 'qualquer texto')))
    await user.upload(campo, arquivo('outra.png', 'image/png'))
    expect(await screen.findByText('A imagem passa de 2 MB. Escolha um arquivo menor.')).toBeInTheDocument()
  })

  it('enviada a capa, a prévia usa a imagem e o filme é salvo com o endereço /uploads/…', async () => {
    let corpo: Record<string, unknown> | null = null
    servidor.use(http.post('*/api/admin/filmes', async ({ request }) => {
      corpo = (await request.json()) as Record<string, unknown>
      return HttpResponse.json({ id: 9, titulo: 'Filme de Teste' }, { status: 201 })
    }))
    const { user } = await abrirFormulario()
    await preencher(user)

    await user.upload(screen.getByLabelText(/Clique para escolher a imagem/), arquivo('capa.png', 'image/png'))
    expect(await screen.findByText('Arquivo escolhido: capa.png')).toBeInTheDocument()
    expect(document.querySelector(`img[src="${URL_CAPA}"]`)).not.toBeNull()

    await user.click(screen.getByRole('button', { name: 'Salvar filme' }))
    await waitFor(() => expect(corpo).not.toBeNull())
    expect(corpo).toMatchObject({ imagemUrl: URL_CAPA, titulo: 'Filme de Teste', anoLancamento: 2020, generoIds: [1] })
    await waitFor(() => expect(screen.getByTestId('rota')).toHaveTextContent(/^\/admin\/filmes$/))
  })
})
