import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { useExcluirGenero, useSalvarGenero } from '../../api/admin'
import { ErroApi } from '../../api/cliente'
import { useGeneros } from '../../api/generos'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { Migalhas } from '../../componentes/Migalhas'
import { useDialogo } from '../../hooks/useDialogo'
import { useTitulo } from '../../hooks/useTitulo'
import { norm, plural } from '../../utils/formatar'

export default function Generos() {
  useTitulo('Gêneros · administração')
  const { data, isPending, isError, refetch } = useGeneros()
  const salvar = useSalvarGenero()
  const excluir = useExcluirGenero()
  const { avisar } = useAvisos()
  const { dialogo, confirmarExclusao, naoPodeExcluir } = useDialogo()

  const [novo, setNovo] = useState('')
  const [erroNovo, setErroNovo] = useState('')
  const campoNovo = useRef<HTMLInputElement>(null)
  const [editId, setEditId] = useState<number | null>(null)
  const [erroEdicao, setErroEdicao] = useState('')
  // Depois de salvar/cancelar, o foco volta ao botão "Renomear" da linha.
  const focarRenomear = useRef<number | null>(null)
  const campoEdicao = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (editId !== null) { campoEdicao.current?.focus(); campoEdicao.current?.select() }
  }, [editId])
  useEffect(() => {
    if (focarRenomear.current !== null && editId === null) {
      document.querySelector<HTMLElement>(`[data-renomear="${focarRenomear.current}"]`)?.focus()
      focarRenomear.current = null
    }
  }, [editId])

  if (isPending) return <Carregando />
  if (isError) return <ErroConsulta aoTentar={() => { void refetch() }} />

  const lista = [...data].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'))
  const max = Math.max(1, ...lista.map((g) => g.qtdFilmes))
  const existe = (nome: string, ignorar?: number) => lista.some((g) => g.id !== ignorar && norm(g.nome) === norm(nome))

  function adicionar(e: FormEvent) {
    e.preventDefault()
    const nome = novo.trim()
    const msg = !nome ? 'Digite o nome do gênero.' : existe(nome) ? 'Já existe um gênero com esse nome.' : ''
    setErroNovo(msg)
    if (msg) { campoNovo.current?.focus(); return }
    salvar.mutate({ nome }, {
      onSuccess: () => { setNovo(''); avisar('positivo', 'Sucesso', `Gênero “${nome}” adicionado.`) },
      onError: (err) => { setErroNovo(err instanceof ErroApi ? (err.errors.nome ?? err.detail) : 'Não foi possível salvar.'); campoNovo.current?.focus() },
    })
  }

  function renomear(e: FormEvent, id: number) {
    e.preventDefault()
    const nome = campoEdicao.current?.value.trim() ?? ''
    const msg = !nome ? 'O nome não pode ficar vazio.' : existe(nome, id) ? 'Já existe um gênero com esse nome.' : ''
    setErroEdicao(msg)
    if (msg) { campoEdicao.current?.focus(); return }
    salvar.mutate({ id, nome }, {
      onSuccess: () => { setEditId(null); focarRenomear.current = id; avisar('positivo', 'Sucesso', `Gênero renomeado para “${nome}”.`) },
      onError: (err) => { setErroEdicao(err instanceof ErroApi ? (err.errors.nome ?? err.detail) : 'Não foi possível salvar.'); campoEdicao.current?.focus() },
    })
  }

  async function aoExcluir(id: number, nome: string, qtd: number) {
    if (qtd > 0) { await naoPodeExcluir('O', 'gênero', nome, qtd, `/admin/filmes?g=${id}`); return }
    if (!await confirmarExclusao('gênero', nome, 'e deixará de aparecer nos filtros. ')) return
    excluir.mutate(id, {
      onSuccess: () => avisar('positivo', 'Sucesso', `Gênero “${nome}” excluído.`),
      onError: (err) => {
        // Outro administrador pode ter vinculado filmes nesse meio-tempo (RN06).
        if (err instanceof ErroApi && err.status === 409) void naoPodeExcluir('O', 'gênero', nome, err.qtdFilmes ?? 1, `/admin/filmes?g=${id}`)
        else avisar('negativo', 'Erro', err instanceof ErroApi ? err.detail : 'Não foi possível excluir o gênero.')
      },
    })
  }

  return (
    <>
      <Migalhas itens={[{ texto: 'Painel', para: '/admin' }, { texto: 'Gêneros' }]} />
      <div className="adm-titulo"><div><h1>Gêneros</h1><p className="mudo" style={{ maxWidth: '64ch' }}>Os gêneros aparecem nos filtros do catálogo. Um gênero que ainda tem filmes vinculados não pode ser excluído.</p></div></div>
      <form noValidate className="cartao" onSubmit={adicionar} style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'flex-start', gap: 16, padding: 20, borderRadius: '0 0 0 32px' }}>
        <div className="campo" style={{ flex: '1 1 280px' }}>
          <label className="campo__rotulo" htmlFor="ng-nome">Novo gênero</label>
          <input ref={campoNovo} className="controle" id="ng-nome" placeholder="Ex.: Policial" maxLength={60} value={novo}
            aria-invalid={erroNovo ? true : undefined} aria-describedby={erroNovo ? 'ng-nome-erro' : undefined}
            onChange={(e) => { setNovo(e.target.value); setErroNovo('') }} />
          {erroNovo && <span className="campo__erro" id="ng-nome-erro">{erroNovo}</span>}
        </div>
        <button className="btn" type="submit" style={{ marginTop: 26 }} disabled={salvar.isPending}>Adicionar gênero</button>
      </form>
      <p role="status" style={{ fontWeight: 600 }}>{plural(lista.length, 'gênero cadastrado', 'gêneros cadastrados')}</p>
      <div className="caixa-tabela">
        <table className="tabela tabela--cartoes" style={{ minWidth: 600 }}>
          <caption className="sr-only">Gêneros cadastrados</caption>
          <thead><tr><th scope="col">Nome</th><th scope="col">Filmes vinculados</th><th scope="col" style={{ textAlign: 'right' }}>Ações</th></tr></thead>
          <tbody>
            {lista.map((g) => (
              <tr key={g.id}>
                <td className="td-filme">
                  {editId === g.id ? (
                    <form className="edicao" noValidate onSubmit={(e) => renomear(e, g.id)} style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'flex-start', gap: 8, maxWidth: 520 }}>
                      <div className="campo" style={{ flex: '1 1 200px' }}>
                        <label className="campo__rotulo" htmlFor={`eg-${g.id}`}>Novo nome</label>
                        <input ref={campoEdicao} className="controle" id={`eg-${g.id}`} defaultValue={g.nome} maxLength={60}
                          aria-invalid={erroEdicao ? true : undefined} aria-describedby={erroEdicao ? `eg-${g.id}-erro` : undefined}
                          onChange={() => setErroEdicao('')} />
                        {erroEdicao && <span className="campo__erro" id={`eg-${g.id}-erro`}>{erroEdicao}</span>}
                      </div>
                      <span style={{ display: 'flex', gap: 8, marginTop: 26 }}>
                        <button className="acao" type="submit" disabled={salvar.isPending}>Salvar</button>
                        <button className="acao" type="button" onClick={() => { setEditId(null); setErroEdicao(''); focarRenomear.current = g.id }}>Cancelar</button>
                      </span>
                    </form>
                  ) : <span style={{ fontWeight: 600 }}>{g.nome}</span>}
                </td>
                <td data-rotulo="Filmes vinculados"><span className="medidor"><span className="medidor__barra" aria-hidden="true"><span style={{ width: `${g.qtdFilmes / max * 100}%` }} /></span>{plural(g.qtdFilmes, 'filme', 'filmes')}</span></td>
                <td className="td-acoes">
                  <span className="acoes">
                    {g.qtdFilmes > 0 && <Link className="acao" to={`/admin/filmes?g=${g.id}`}>Ver filmes<span className="sr-only"> de {g.nome}</span></Link>}
                    <button type="button" className="acao" data-renomear={g.id} onClick={() => { setErroEdicao(''); setEditId(g.id) }}>Renomear<span className="sr-only"> {g.nome}</span></button>
                    <button type="button" className="acao acao--excluir" disabled={excluir.isPending} onClick={() => { void aoExcluir(g.id, g.nome, g.qtdFilmes) }}>Excluir<span className="sr-only"> {g.nome}</span></button>
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {dialogo}
    </>
  )
}
