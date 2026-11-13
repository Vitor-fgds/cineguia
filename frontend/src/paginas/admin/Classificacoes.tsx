import { useEffect, useRef, useState, type FormEvent } from 'react'
import { useExcluirClassificacao, useSalvarClassificacao } from '../../api/admin'
import { useClassificacoes } from '../../api/classificacoes'
import { ErroApi } from '../../api/cliente'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { Migalhas } from '../../componentes/Migalhas'
import { Selo } from '../../componentes/Selo'
import { useDialogo } from '../../hooks/useDialogo'
import { useTitulo } from '../../hooks/useTitulo'
import { norm, plural } from '../../utils/formatar'

export default function Classificacoes() {
  useTitulo('Classificações · administração')
  const { data, isPending, isError, refetch } = useClassificacoes()
  const salvar = useSalvarClassificacao()
  const excluir = useExcluirClassificacao()
  const { avisar } = useAvisos()
  const { dialogo, confirmarExclusao, naoPodeExcluir } = useDialogo()

  const [nome, setNome] = useState('')
  const [descricao, setDescricao] = useState('')
  const [erroNovo, setErroNovo] = useState('')
  const campoNovo = useRef<HTMLInputElement>(null)
  const [editId, setEditId] = useState<number | null>(null)
  const [erroEdicao, setErroEdicao] = useState('')
  const focarEditar = useRef<number | null>(null)
  const campoNome = useRef<HTMLInputElement>(null)
  const campoDescricao = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (editId !== null) { campoNome.current?.focus(); campoNome.current?.select() }
  }, [editId])
  useEffect(() => {
    if (focarEditar.current !== null && editId === null) {
      document.querySelector<HTMLElement>(`[data-editar="${focarEditar.current}"]`)?.focus()
      focarEditar.current = null
    }
  }, [editId])

  if (isPending) return <Carregando />
  if (isError) return <ErroConsulta aoTentar={() => { void refetch() }} />

  const lista = data
  const max = Math.max(1, ...lista.map((c) => c.qtdFilmes))
  const existe = (n: string, ignorar?: number) => lista.some((c) => c.id !== ignorar && norm(c.nome) === norm(n))
  const mensagemDe = (err: unknown) => err instanceof ErroApi ? (err.errors.nome ?? err.detail) : 'Não foi possível salvar.'

  function adicionar(e: FormEvent) {
    e.preventDefault()
    const n = nome.trim()
    const msg = !n ? 'Digite o nome da classificação.' : existe(n) ? 'Já existe uma classificação com esse nome.' : ''
    setErroNovo(msg)
    if (msg) { campoNovo.current?.focus(); return }
    salvar.mutate({ nome: n, descricao: descricao.trim() }, {
      onSuccess: () => { setNome(''); setDescricao(''); avisar('positivo', 'Sucesso', `Classificação “${n}” adicionada.`) },
      onError: (err) => { setErroNovo(mensagemDe(err)); campoNovo.current?.focus() },
    })
  }

  function atualizar(e: FormEvent, id: number) {
    e.preventDefault()
    const n = campoNome.current?.value.trim() ?? ''
    const msg = !n ? 'O nome não pode ficar vazio.' : existe(n, id) ? 'Já existe uma classificação com esse nome.' : ''
    setErroEdicao(msg)
    if (msg) { campoNome.current?.focus(); return }
    salvar.mutate({ id, nome: n, descricao: campoDescricao.current?.value.trim() ?? '' }, {
      onSuccess: () => { setEditId(null); focarEditar.current = id; avisar('positivo', 'Sucesso', `Classificação “${n}” atualizada.`) },
      onError: (err) => { setErroEdicao(mensagemDe(err)); campoNome.current?.focus() },
    })
  }

  async function aoExcluir(id: number, n: string, qtd: number) {
    if (qtd > 0) { await naoPodeExcluir('A', 'classificação', n, qtd, `/admin/filmes?c=${id}`); return }
    if (!await confirmarExclusao('classificação', n, 'e deixará de aparecer nos filtros. ')) return
    excluir.mutate(id, {
      onSuccess: () => avisar('positivo', 'Sucesso', `Classificação “${n}” excluída.`),
      onError: (err) => {
        if (err instanceof ErroApi && err.status === 409) void naoPodeExcluir('A', 'classificação', n, err.qtdFilmes ?? 1, `/admin/filmes?c=${id}`)
        else avisar('negativo', 'Erro', err instanceof ErroApi ? err.detail : 'Não foi possível excluir a classificação.')
      },
    })
  }

  return (
    <>
      <Migalhas itens={[{ texto: 'Painel', para: '/admin' }, { texto: 'Classificações' }]} />
      <div className="adm-titulo"><div><h1>Classificações</h1><p className="mudo" style={{ maxWidth: '64ch' }}>Cada filme tem exatamente uma classificação indicativa. Uma classificação com filmes vinculados não pode ser excluída.</p></div></div>
      <form noValidate className="cartao" onSubmit={adicionar} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(220px,100%),1fr))', gap: 16, alignItems: 'start', padding: 20, borderRadius: '0 0 0 32px' }}>
        <div className="campo">
          <label className="campo__rotulo" htmlFor="nc-nome">Nova classificação</label>
          <input ref={campoNovo} className="controle" id="nc-nome" placeholder="Ex.: 18 anos" maxLength={40} value={nome}
            aria-invalid={erroNovo ? true : undefined} aria-describedby={erroNovo ? 'nc-nome-erro' : undefined}
            onChange={(e) => { setNome(e.target.value); setErroNovo('') }} />
          {erroNovo && <span className="campo__erro" id="nc-nome-erro">{erroNovo}</span>}
        </div>
        <div className="campo">
          <label className="campo__rotulo" htmlFor="nc-desc">Descrição</label>
          <input className="controle" id="nc-desc" maxLength={120} placeholder="Ex.: Não recomendado para menores de 18 anos" value={descricao} onChange={(e) => setDescricao(e.target.value)} />
        </div>
        <button className="btn" type="submit" style={{ marginTop: 26 }} disabled={salvar.isPending}>Adicionar classificação</button>
      </form>
      <p role="status" style={{ fontWeight: 600 }}>{plural(lista.length, 'classificação cadastrada', 'classificações cadastradas')}</p>
      <ul className="lista-cartoes">
        {lista.map((c) => editId === c.id ? (
          <li key={c.id}>
            <form className="edicao pilha" noValidate style={{ gap: 14 }} onSubmit={(e) => atualizar(e, c.id)}>
              <span className="t-label mudo">Editando</span>
              <div className="campo">
                <label className="campo__rotulo" htmlFor={`ec-${c.id}`}>Nome</label>
                <input ref={campoNome} className="controle" id={`ec-${c.id}`} defaultValue={c.nome} maxLength={40}
                  aria-invalid={erroEdicao ? true : undefined} aria-describedby={erroEdicao ? `ec-${c.id}-erro` : undefined}
                  onChange={() => setErroEdicao('')} />
                {erroEdicao && <span className="campo__erro" id={`ec-${c.id}-erro`}>{erroEdicao}</span>}
              </div>
              <div className="campo">
                <label className="campo__rotulo" htmlFor={`ecd-${c.id}`}>Descrição</label>
                <input ref={campoDescricao} className="controle" id={`ecd-${c.id}`} defaultValue={c.descricao ?? ''} maxLength={120} />
              </div>
              <span style={{ display: 'flex', gap: 8 }}>
                <button className="acao" type="submit" disabled={salvar.isPending}>Salvar</button>
                <button className="acao" type="button" onClick={() => { setEditId(null); setErroEdicao(''); focarEditar.current = c.id }}>Cancelar</button>
              </span>
            </form>
          </li>
        ) : (
          <li key={c.id}>
            <div style={{ display: 'flex', alignItems: 'flex-start', gap: 14 }}>
              <Selo classificacao={c} tamanho="g" />
              <span className="pilha" style={{ gap: 4 }}><span className="t-subheading">{c.nome}</span><span className="t-small mudo">{c.descricao || 'Sem descrição'}</span></span>
            </div>
            <span className="medidor" style={{ marginTop: 'auto' }}><span className="medidor__barra" aria-hidden="true"><span style={{ width: `${c.qtdFilmes / max * 100}%` }} /></span>{plural(c.qtdFilmes, 'filme', 'filmes')}</span>
            <span className="acoes" style={{ justifyContent: 'flex-start', paddingTop: 14, borderTop: '1px solid var(--line)' }}>
              <button type="button" className="acao" data-editar={c.id} onClick={() => { setErroEdicao(''); setEditId(c.id) }}>Editar<span className="sr-only"> {c.nome}</span></button>
              <button type="button" className="acao acao--excluir" disabled={excluir.isPending} onClick={() => { void aoExcluir(c.id, c.nome, c.qtdFilmes) }}>Excluir<span className="sr-only"> {c.nome}</span></button>
            </span>
          </li>
        ))}
      </ul>
      {dialogo}
    </>
  )
}
