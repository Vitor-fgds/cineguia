import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useRef, useState } from 'react'
import { useForm, useWatch, type Control, type Resolver } from 'react-hook-form'
import { Link, useNavigate, useParams } from 'react-router'
import { z } from 'zod'
import { useFilmeFormulario, useSalvarFilme } from '../../api/admin'
import { useClassificacoes } from '../../api/classificacoes'
import { ErroApi } from '../../api/cliente'
import { useGeneros } from '../../api/generos'
import type { FilmeFormulario, FilmeRequest } from '../../api/tipos'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Campo, CampoTexto } from '../../componentes/Campo'
import { Capa } from '../../componentes/Capa'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { Marcar } from '../../componentes/Marcar'
import { Migalhas } from '../../componentes/Migalhas'
import { Nota } from '../../componentes/Nota'
import { OpcoesClassificacao } from '../../componentes/Opcoes'
import { ResumoErros, type ErroCampo } from '../../componentes/ResumoErros'
import { Selecao } from '../../componentes/Selecao'
import { Selo } from '../../componentes/Selo'
import { ZonaEnvio } from '../../componentes/ZonaEnvio'
import { Vazio } from '../../componentes/Vazio'
import { useTitulo } from '../../hooks/useTitulo'
import { fmtData } from '../../utils/formatar'

const ANO_MAX = new Date().getFullYear() + 1

/** Espelha as regras do `FilmeRequest` do backend, com as mensagens do protótipo. Os campos são texto até o envio. */
type ModoCapa = 'arquivo' | 'url'

const criarEsquema = (modo: ModoCapa) => z.object({
  titulo: z.string().trim().min(1, 'Informe o título do filme.').max(150, 'O título pode ter no máximo 150 caracteres.'),
  ano: z.string().trim().min(1, 'Informe o ano de lançamento.')
    .refine((v) => !v || (/^\d{4}$/.test(v) && Number(v) >= 1888 && Number(v) <= ANO_MAX), `Use um ano entre 1888 e ${ANO_MAX}.`),
  duracao: z.string().trim().refine((v) => !v || (/^\d+$/.test(v) && Number(v) >= 1 && Number(v) <= 1000), 'Use um número de minutos entre 1 e 1000.'),
  nota: z.string().trim().refine((v) => {
    if (!v) return true
    const n = Number(v.replace(',', '.'))
    return !Number.isNaN(n) && n >= 0 && n <= 10
  }, 'A nota vai de 0 a 10, como 8,7.'),
  sinopse: z.string().trim().min(1, 'Escreva a sinopse.'),
  imagem: z.string().trim().min(1, modo === 'arquivo' ? 'Envie a imagem da capa ou informe a URL.' : 'Informe a URL da imagem da capa.').max(500, 'A URL da capa pode ter no máximo 500 caracteres.')
    .regex(/^(https:\/\/\S+|\/(capas|uploads)\/(?!\S*\.\.)\S+)$/, 'A capa deve começar com https://, /capas/ ou /uploads/.'),
  generos: z.array(z.string()).min(1, 'Escolha ao menos um gênero.'),
  classif: z.string().min(1, 'Escolha uma classificação.'),
  link: z.string().trim().min(1, 'Informe o link de streaming.').max(500, 'O link pode ter no máximo 500 caracteres.')
    .regex(/^https?:\/\/[^\s/]+\.\S+$/i, 'O link deve começar com http:// ou https://, como https://plataforma.com/filme.'),
  plataforma: z.string().trim().max(50, 'A plataforma pode ter no máximo 50 caracteres.'),
})
type Dados = z.infer<ReturnType<typeof criarEsquema>>
type Campos = keyof Dados

/** Campo do formulário → id do elemento que recebe o foco pelo resumo de erros. */
const IDS: Record<Campos, string> = {
  titulo: 'ff-titulo', ano: 'ff-ano', duracao: 'ff-duracao', nota: 'ff-nota', sinopse: 'ff-sinopse',
  imagem: 'ff-url', generos: 'ff-generos', classif: 'ff-classif', link: 'ff-link', plataforma: 'ff-plataforma',
}
/** Campo da API (`FilmeRequest`) → campo do formulário. */
const DA_API: Record<string, Campos> = {
  titulo: 'titulo', anoLancamento: 'ano', duracaoMin: 'duracao', nota: 'nota', sinopse: 'sinopse', imagemUrl: 'imagem',
  generoIds: 'generos', classificacaoId: 'classif', linkStreaming: 'link', plataforma: 'plataforma',
}

const vazio: Dados = { titulo: '', ano: '', duracao: '', nota: '', sinopse: '', imagem: '', generos: [], classif: '', link: '', plataforma: '' }

function iniciais(f?: FilmeFormulario): Dados {
  if (!f) return vazio
  return {
    titulo: f.titulo, ano: String(f.anoLancamento), duracao: f.duracaoMin ? String(f.duracaoMin) : '',
    nota: f.minhaNota != null ? String(f.minhaNota).replace('.', ',') : '', sinopse: f.sinopse, imagem: f.imagemUrl,
    generos: f.generoIds.map(String), classif: String(f.classificacaoId), link: f.linkStreaming, plataforma: f.plataforma ?? '',
  }
}

function paraRequisicao(d: Dados): FilmeRequest {
  return {
    titulo: d.titulo, anoLancamento: Number(d.ano), duracaoMin: d.duracao ? Number(d.duracao) : null, sinopse: d.sinopse,
    imagemUrl: d.imagem, linkStreaming: d.link, plataforma: d.plataforma || null,
    generoIds: d.generos.map(Number), classificacaoId: Number(d.classif),
    nota: d.nota ? Math.round(Number(d.nota.replace(',', '.')) * 10) / 10 : null,
  }
}

/** Cartão como o visitante verá, atualizado a cada tecla. */
function Previa({ control, id }: { control: Control<Dados>, id?: number }) {
  const v = useWatch({ control })
  const generos = useGeneros().data
  const classificacoes = useClassificacoes().data
  const classif = classificacoes?.find((c) => String(c.id) === v.classif)
  const nomes = (v.generos ?? []).map((gid) => generos?.find((g) => String(g.id) === gid)?.nome).filter(Boolean).join(', ')
  const titulo = v.titulo?.trim() || 'Título do filme'
  const nota = v.nota?.trim() ? Number(v.nota.replace(',', '.')) : null
  return (
    <div className="card-filme" style={{ pointerEvents: 'none' }} role="group" aria-label="Prévia do cartão do filme">
      <Capa id={id} titulo={titulo} imagemUrl={v.imagem?.trim()} />
      <span className="card-filme__corpo">
        <span className="card-filme__topo"><span className="card-filme__titulo">{titulo}</span>{classif && <Selo classificacao={classif} />}</span>
        <span className="card-filme__meta">{v.ano || 'Ano'} · {nomes || 'Gêneros'}</span>
        <Nota valor={nota != null && !Number.isNaN(nota) ? nota : null} />
      </span>
    </div>
  )
}

function Formulario({ filme }: { filme?: FilmeFormulario }) {
  const editando = Boolean(filme)
  const navegar = useNavigate()
  const { avisar } = useAvisos()
  const salvar = useSalvarFilme(filme?.id)
  const generos = useGeneros().data ?? []
  // Novo filme começa em "Enviar arquivo"; editar abre em "Informar URL", salvo capa já enviada.
  const [modoCapa, setModoCapa] = useState<ModoCapa>(!filme || filme.imagemUrl.startsWith('/uploads/') ? 'arquivo' : 'url')
  const modoRef = useRef(modoCapa)
  useEffect(() => { modoRef.current = modoCapa }, [modoCapa])
  const resolver: Resolver<Dados> = (valores, contexto, opcoes) => zodResolver(criarEsquema(modoRef.current))(valores, contexto, opcoes)
  const { register, handleSubmit, control, setError, setValue, getValues, clearErrors, formState: { errors, submitCount, isDirty, isSubmitSuccessful } } = useForm<Dados>({
    resolver,
    defaultValues: iniciais(filme),
    shouldFocusError: false, // o foco vai para o resumo de erros, como no protótipo
  })

  const imagemAtual = useWatch({ control, name: 'imagem' }) ?? ''

  // Avisa antes de fechar a aba ou recarregar com alterações não salvas.
  const perderia = isDirty && !isSubmitSuccessful
  useEffect(() => {
    if (!perderia) return
    const avisar = (e: BeforeUnloadEvent) => e.preventDefault()
    window.addEventListener('beforeunload', avisar)
    return () => window.removeEventListener('beforeunload', avisar)
  }, [perderia])

  const resumo: ErroCampo[] = (Object.keys(IDS) as Campos[]).flatMap((campo) => {
    const mensagem = errors[campo]?.message
    const id = campo === 'imagem' && modoCapa === 'arquivo' ? 'ff-arquivo' : IDS[campo]
    return typeof mensagem === 'string' ? [{ id, mensagem }] : []
  })
  const erro = (campo: Campos) => {
    const m = errors[campo]?.message
    return typeof m === 'string' ? m : undefined
  }

  function trocarModo(modo: ModoCapa) {
    if (modo === modoCapa) return
    // Em "Enviar arquivo" só vale uma capa já enviada; uma URL digitada sai do campo.
    if (modo === 'arquivo' && !getValues('imagem').startsWith('/uploads/')) setValue('imagem', '', { shouldDirty: true })
    clearErrors('imagem')
    setModoCapa(modo)
  }

  function enviar(d: Dados) {
    salvar.mutate(paraRequisicao(d), {
      onSuccess: (salvo) => {
        avisar('positivo', 'Sucesso', editando ? `Alterações em “${salvo.titulo}” salvas.` : `Filme “${salvo.titulo}” cadastrado.`)
        navegar('/admin/filmes')
      },
      onError: (e) => {
        // Erros por campo vindos da API (RN03 a RN05) aparecem no campo e no resumo.
        let mapeou = false
        if (e instanceof ErroApi) {
          for (const [chave, mensagem] of Object.entries(e.errors)) {
            const campo = DA_API[chave.replace(/\[\d+\]$/, '')]
            if (campo) { setError(campo, { type: 'server', message: mensagem }); mapeou = true }
          }
        }
        if (!mapeou) avisar('negativo', 'Erro', e instanceof ErroApi ? e.detail : 'Não foi possível salvar o filme.')
      },
    })
  }

  return (
    <>
      <Migalhas itens={[{ texto: 'Painel', para: '/admin' }, { texto: 'Filmes', para: '/admin/filmes' }, { texto: editando ? 'Editar filme' : 'Cadastrar filme' }]} />
      <div className="adm-titulo">
        <div>
          <h1>{editando ? 'Editar filme' : 'Cadastrar filme'}</h1>
          <p className="mudo">{editando ? 'Altere qualquer campo e salve. As mudanças aparecem na hora para os visitantes.' : 'Preencha os dados. O filme aparece no catálogo assim que for salvo.'}</p>
        </div>
        {filme && <span className="t-code mudo" style={{ fontSize: 13 }}>Criado em {fmtData(filme.criadoEm)} · atualizado em {fmtData(filme.atualizadoEm)}</span>}
      </div>
      <ResumoErros key={submitCount} erros={resumo} />
      <div className="form-adm">
        <form noValidate onSubmit={(e) => { void handleSubmit(enviar)(e) }}>
          <p className="t-small mudo">Campos com * são obrigatórios.</p>
          <fieldset className="bloco">
            <legend>Dados do filme</legend>
            <Campo id="ff-titulo" rotulo="Título *" maxLength={150} dica="Até 150 caracteres." erro={erro('titulo')} {...register('titulo')} />
            <div className="grade-3">
              <Campo id="ff-ano" rotulo="Ano de lançamento *" inputMode="numeric" placeholder="Ex.: 2014" erro={erro('ano')} {...register('ano')} />
              <Campo id="ff-duracao" rotulo="Duração (minutos)" inputMode="numeric" placeholder="Ex.: 169" erro={erro('duracao')} {...register('duracao')} />
              <Campo id="ff-nota" rotulo="Nota (0 a 10)" inputMode="decimal" placeholder="Ex.: 8,7" erro={erro('nota')} {...register('nota')} />
            </div>
            <p className="campo__dica" style={{ marginTop: -8 }}>A nota é a sua avaliação. A nota do catálogo é a média das avaliações dos administradores.</p>
            <CampoTexto id="ff-sinopse" rotulo="Sinopse *" rows={4} dica="Um resumo curto, sem revelar o final." erro={erro('sinopse')} {...register('sinopse')} />
          </fieldset>
          <fieldset className="bloco">
            <legend>Capa *</legend>
            <div className="segmentos" role="group" aria-label="Como informar a capa">
              <button type="button" aria-pressed={modoCapa === 'arquivo'} onClick={() => trocarModo('arquivo')}>Enviar arquivo</button>
              <button type="button" aria-pressed={modoCapa === 'url'} onClick={() => trocarModo('url')}>Informar URL</button>
            </div>
            {modoCapa === 'arquivo'
              ? <ZonaEnvio enviada={imagemAtual.startsWith('/uploads/')} erroFormulario={erro('imagem')}
                  aoEnviar={(url) => setValue('imagem', url, { shouldDirty: true, shouldValidate: true })} />
              : <Campo id="ff-url" rotulo="URL da imagem" type="url" placeholder="https://… ou /uploads/arquivo.jpg" erro={erro('imagem')} {...register('imagem')} />}
          </fieldset>
          <fieldset className="bloco">
            <legend>Gênero e classificação</legend>
            <div className="pilha" style={{ gap: 10 }} role="group" aria-labelledby="rot-generos" id="ff-generos" tabIndex={-1}
              aria-describedby={erro('generos') ? 'ff-generos-erro' : undefined}>
              <span className="campo__rotulo" id="rot-generos">Gêneros * <small>(escolha ao menos um)</small></span>
              <div className="grade-generos">
                {[...generos].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')).map((g) => (
                  <Marcar key={g.id} value={String(g.id)} {...register('generos')}>{g.nome}</Marcar>
                ))}
              </div>
              {erro('generos') && <span className="campo__erro" id="ff-generos-erro">{erro('generos')}</span>}
            </div>
            <div style={{ maxWidth: 320 }}>
              <Selecao id="ff-classif" rotulo="Classificação *" erro={erro('classif')} {...register('classif')}>
                <OpcoesClassificacao todos="Escolha uma classificação" />
              </Selecao>
              <span className="campo__dica">Cada filme tem exatamente uma.</span>
            </div>
          </fieldset>
          <fieldset className="bloco">
            <legend>Onde assistir</legend>
            <Campo id="ff-link" rotulo="Link de streaming *" type="url" placeholder="https://plataforma.com/filme/nome-do-filme"
              dica="Comece com http:// ou https://. É para onde o botão Assistir agora leva." erro={erro('link')} {...register('link')} />
            <Campo id="ff-plataforma" rotulo="Plataforma" maxLength={50} placeholder="Ex.: Netflix" erro={erro('plataforma')} {...register('plataforma')} />
          </fieldset>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
            <button className="btn btn--lg" type="submit" disabled={salvar.isPending}>{salvar.isPending ? 'Salvando…' : editando ? 'Salvar alterações' : 'Salvar filme'}</button>
            <Link className="btn btn--contorno btn--lg" to="/admin/filmes">Cancelar</Link>
          </div>
        </form>
        <aside className="previa" aria-label="Prévia do cartão">
          <span className="t-label mudo">Como o visitante verá</span>
          <Previa control={control} id={filme?.id} />
          <div className="caixa-ambar">
            <span className="t-label" style={{ color: '#52616b' }}>Regras do cadastro</span>
            <span>Título, sinopse, capa e link são obrigatórios.</span>
            <span>Ao menos um gênero e exatamente uma classificação.</span>
            <span>O link deve começar com http:// ou https://.</span>
            <span>Não pode haver dois filmes com o mesmo título e ano.</span>
          </div>
        </aside>
      </div>
    </>
  )
}

export default function FormFilme() {
  const { id: param } = useParams()
  const id = param === undefined ? undefined : Number(param)
  const idValido = id !== undefined && Number.isInteger(id) && id > 0
  const filme = useFilmeFormulario(idValido ? id : undefined)
  const generos = useGeneros()
  const classificacoes = useClassificacoes()
  useTitulo(param === undefined ? 'Cadastrar filme' : 'Editar filme')

  const naoEncontrado = param !== undefined && (!idValido || (filme.error instanceof ErroApi && filme.error.status === 404))
  if (naoEncontrado) {
    return (
      <Vazio>
        <h1 className="t-heading">Filme não encontrado.</h1>
        <p className="mudo">Ele pode ter sido excluído.</p>
        <div><Link className="btn" to="/admin/filmes">Voltar à lista</Link></div>
      </Vazio>
    )
  }
  const erro = filme.isError || generos.isError || classificacoes.isError
  if (erro) return <ErroConsulta aoTentar={() => { void filme.refetch(); void generos.refetch(); void classificacoes.refetch() }} />
  // Só monta o formulário com tudo carregado: os valores iniciais (gêneros marcados, classificação) são lidos uma vez.
  if (generos.isPending || classificacoes.isPending || (idValido && filme.isPending)) return <Carregando />
  return <Formulario key={filme.data?.id ?? 'novo'} filme={filme.data} />
}
