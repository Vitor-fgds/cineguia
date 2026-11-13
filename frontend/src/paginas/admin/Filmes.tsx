import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { useExcluirFilme, usePainel } from '../../api/admin'
import { ErroApi } from '../../api/cliente'
import { useFilmes } from '../../api/filmes'
import { CelulaClassificacao, CelulaFilme } from '../../componentes/CelulaFilme'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { Migalhas } from '../../componentes/Migalhas'
import { OpcoesClassificacao, OpcoesGenero } from '../../componentes/Opcoes'
import { Paginacao } from '../../componentes/Paginacao'
import { Selecao } from '../../componentes/Selecao'
import { useDialogo } from '../../hooks/useDialogo'
import { useTitulo } from '../../hooks/useTitulo'
import { fmtNota, plural } from '../../utils/formatar'

const POR_PAGINA = 50
const inteiro = (v: string) => (/^\d+$/.test(v) ? Number(v) : undefined)

export default function Filmes() {
  useTitulo('Filmes · administração')
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? ''
  const g = params.get('g') ?? ''
  const c = params.get('c') ?? ''
  const p = Math.max(1, parseInt(params.get('p') ?? '', 10) || 1)

  const filmes = useFilmes({ q, genero: inteiro(g), classificacao: inteiro(c), ordem: 'titulo', pagina: p, tamanho: POR_PAGINA })
  const painel = usePainel()
  const excluir = useExcluirFilme()
  const { avisar } = useAvisos()
  const { dialogo, confirmarExclusao } = useDialogo()

  // Busca: o texto digitado vai para a URL após 300 ms; mudanças da URL voltam para o campo.
  const [texto, setTexto] = useState(q)
  const [qAnterior, setQAnterior] = useState(q)
  if (q !== qAnterior) { setQAnterior(q); setTexto(q) }
  const temporizador = useRef<number | undefined>(undefined)
  useEffect(() => () => window.clearTimeout(temporizador.current), [])

  function atualizar(mudancas: Partial<Record<'q' | 'g' | 'c' | 'p', string>>, replace = false) {
    const novo = new URLSearchParams(params)
    for (const [k, v] of Object.entries({ q, g, c, p: String(p), ...mudancas })) {
      if (!v || (k === 'p' && v === '1')) novo.delete(k)
      else novo.set(k, v)
    }
    setParams(novo, { replace })
  }

  function digitar(valor: string) {
    setTexto(valor)
    window.clearTimeout(temporizador.current)
    temporizador.current = window.setTimeout(() => atualizar({ q: valor.trim(), p: '' }, true), 300)
  }

  async function aoExcluir(id: number, titulo: string) {
    if (!await confirmarExclusao('filme', titulo, 'do catálogo e deixará de aparecer para os visitantes. ')) return
    excluir.mutate(id, {
      onSuccess: () => avisar('positivo', 'Sucesso', `O filme “${titulo}” foi excluído.`),
      onError: (e) => avisar('negativo', 'Erro', e instanceof ErroApi ? e.detail : 'Não foi possível excluir o filme.'),
    })
  }

  const lista = filmes.data
  return (
    <>
      <Migalhas itens={[{ texto: 'Painel', para: '/admin' }, { texto: 'Filmes' }]} />
      <div className="adm-titulo">
        <div><h1>Filmes</h1><p className="mudo">Todos os filmes do catálogo. Use a busca e os filtros para achar um registro.</p></div>
        <Link className="btn" to="/admin/filmes/novo">Cadastrar filme</Link>
      </div>
      <div role="search" aria-label="Filtrar filmes" className="cartao" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(200px,100%),1fr))', gap: 16, alignItems: 'end', padding: 20 }}>
        <div className="campo">
          <label className="campo__rotulo" htmlFor="a-q">Buscar por título</label>
          <input className="controle" id="a-q" type="search" placeholder="Digite parte do título" autoComplete="off" value={texto} onChange={(e) => digitar(e.target.value)} />
        </div>
        <Selecao id="a-g" rotulo="Gênero" value={g} onChange={(e) => atualizar({ g: e.target.value, p: '' })}><OpcoesGenero todos="Todos" /></Selecao>
        <Selecao id="a-c" rotulo="Classificação" value={c} onChange={(e) => atualizar({ c: e.target.value, p: '' })}><OpcoesClassificacao todos="Todas" /></Selecao>
      </div>

      {filmes.isPending ? <Carregando /> : filmes.isError ? <ErroConsulta aoTentar={() => { void filmes.refetch() }} /> : lista && (
        <>
          <p role="status" style={{ fontWeight: 600 }}>
            {lista.totalItens} de {plural(painel.data?.filmes ?? lista.totalItens, 'filme', 'filmes')}
          </p>
          <div className="caixa-tabela">
            <table className="tabela tabela--cartoes" style={{ minWidth: 860 }}>
              <caption className="sr-only">Filmes cadastrados</caption>
              <thead><tr><th scope="col">Filme</th><th scope="col">Gêneros</th><th scope="col">Classificação</th><th scope="col">Nota</th><th scope="col">Link de streaming</th><th scope="col" style={{ textAlign: 'right' }}>Ações</th></tr></thead>
              <tbody>
                {lista.itens.map((f) => (
                  <tr key={f.id}>
                    <td className="td-filme"><CelulaFilme id={f.id} titulo={f.titulo} imagemUrl={f.imagemUrl} apoio={<>{f.anoLancamento}{f.duracaoMin ? ` · ${f.duracaoMin} min` : ''}</>} /></td>
                    <td className="t-small" data-rotulo="Gêneros">{f.generos.map((x) => x.nome).join(', ')}</td>
                    <td data-rotulo="Classificação"><CelulaClassificacao classificacao={f.classificacao} nowrap /></td>
                    <td data-rotulo="Nota" style={{ font: '500 14px/22px var(--font-mono)' }}>{f.nota != null ? fmtNota(f.nota) : '—'}</td>
                    <td className="t-code mudo" data-rotulo="Link" style={{ fontSize: 13, maxWidth: 240, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{f.linkStreaming.replace(/^https?:\/\//, '')}</td>
                    <td className="td-acoes">
                      <span className="acoes">
                        <Link className="acao" to={`/filmes/${f.id}`}>Ver<span className="sr-only"> {f.titulo} no site</span></Link>
                        <Link className="acao" to={`/admin/filmes/${f.id}/editar`}>Editar<span className="sr-only"> {f.titulo}</span></Link>
                        <button type="button" className="acao acao--excluir" disabled={excluir.isPending} onClick={() => { void aoExcluir(f.id, f.titulo) }}>Excluir<span className="sr-only"> {f.titulo}</span></button>
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {lista.itens.length === 0 && <p className="mudo" style={{ padding: '28px 20px' }}>Nenhum filme encontrado com esses filtros.</p>}
          </div>
          {lista.totalPaginas > 1 && (
            <Paginacao pagina={p} totalPaginas={lista.totalPaginas} totalItens={lista.totalItens} tamanho={POR_PAGINA}
              aoMudar={(n) => atualizar({ p: String(n) })} rotulo="Páginas da lista de filmes" />
          )}
        </>
      )}
      {dialogo}
    </>
  )
}
