import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { useClassificacoes } from '../../api/classificacoes'
import { useFilmes } from '../../api/filmes'
import { useGeneros } from '../../api/generos'
import type { Ordem } from '../../api/tipos'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { GradeFilmes } from '../../componentes/GradeFilmes'
import { OpcoesClassificacao, OpcoesGenero } from '../../componentes/Opcoes'
import { Paginacao } from '../../componentes/Paginacao'
import { Selo } from '../../componentes/Selo'
import { Vazio } from '../../componentes/Vazio'
import { useTitulo } from '../../hooks/useTitulo'
import { ORDENS, plural } from '../../utils/formatar'

const POR_PAGINA = 8
type Mudancas = Partial<Record<'q' | 'g' | 'c' | 'o' | 'p', string>>

const inteiro = (v: string) => (/^\d+$/.test(v) ? Number(v) : undefined)

export default function Catalogo() {
  useTitulo('Catálogo')
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? ''
  const g = params.get('g') ?? ''
  const c = params.get('c') ?? ''
  const o = (ORDENS.some(([v]) => v === params.get('o')) ? params.get('o') : 'titulo') as Ordem
  const p = Math.max(1, parseInt(params.get('p') ?? '', 10) || 1)

  const generos = useGeneros()
  const classificacoes = useClassificacoes()
  const filmes = useFilmes({ q, genero: inteiro(g), classificacao: inteiro(c), ordem: o, pagina: p, tamanho: POR_PAGINA })

  // Campo de busca: o texto digitado vai para a URL após 300 ms; mudanças da URL (voltar, chip) voltam para o campo.
  const [texto, setTexto] = useState(q)
  const [qAnterior, setQAnterior] = useState(q)
  if (q !== qAnterior) { setQAnterior(q); setTexto(q) }
  const temporizador = useRef<number | undefined>(undefined)
  const campoBusca = useRef<HTMLInputElement>(null)
  const resultados = useRef<HTMLDivElement>(null)
  const [aberto, setAberto] = useState(Boolean(g || c))

  function atualizar(mudancas: Mudancas, replace = false) {
    const novo = new URLSearchParams(params)
    const valores = { q, g, c, o, p: String(p), ...mudancas }
    for (const [k, v] of Object.entries(valores)) {
      if (!v || (k === 'o' && v === 'titulo') || (k === 'p' && v === '1')) novo.delete(k)
      else novo.set(k, v)
    }
    setParams(novo, { replace })
  }

  function digitar(valor: string) {
    setTexto(valor)
    window.clearTimeout(temporizador.current)
    temporizador.current = window.setTimeout(() => atualizar({ q: valor.trim(), p: '' }, true), 300)
  }
  useEffect(() => () => window.clearTimeout(temporizador.current), [])

  function limpar() {
    window.clearTimeout(temporizador.current)
    setTexto('')
    atualizar({ q: '', g: '', c: '', p: '' })
    campoBusca.current?.focus()
  }

  const total = filmes.data?.totalItens ?? 0
  const totalPaginas = Math.max(1, filmes.data?.totalPaginas ?? 1)
  const nomeGenero = generos.data?.find((x) => String(x.id) === g)?.nome
  const nomeClassif = classificacoes.data?.find((x) => String(x.id) === c)?.nome

  // Página além do fim (link antigo): volta para a última.
  useEffect(() => {
    if (filmes.data && !filmes.isPlaceholderData && p > totalPaginas) atualizar({ p: String(totalPaginas) }, true)
  })

  const chips: Array<[keyof Mudancas, string]> = []
  if (q) chips.push(['q', `Título contém “${q}”`])
  if (g && nomeGenero) chips.push(['g', `Gênero: ${nomeGenero}`])
  if (c && nomeClassif) chips.push(['c', `Classificação: ${nomeClassif}`])

  function irParaPagina(n: number) {
    atualizar({ p: String(n) })
    resultados.current?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }

  const resumo = !filmes.data ? '' : total === 0 ? 'Nenhum filme encontrado' : plural(total, 'filme encontrado', 'filmes encontrados')

  return (
    <>
      <section className="cab-pagina">
        <div className="cab-pagina__forma" aria-hidden="true" />
        <div className="container" style={{ position: 'relative' }}>
          <nav className="migalhas" aria-label="Você está em"><Link to="/">Início</Link><span aria-hidden="true">/</span><span aria-current="page">Catálogo</span></nav>
          <h1>Catálogo de filmes</h1>
          <p className="mudo" style={{ maxWidth: '60ch' }}>Use a busca e os filtros juntos para chegar mais rápido ao filme. Os resultados mudam na hora.</p>
        </div>
      </section>
      <div className="container layout-catalogo">
        <aside className={aberto ? 'filtros aberto' : 'filtros'} aria-labelledby="titulo-filtros">
          <div className="filtros__cab">
            <h2 id="titulo-filtros" className="t-subheading">Filtrar</h2>
            <button type="button" className="link-botao" hidden={!chips.length} onClick={limpar}>Limpar filtros</button>
          </div>
          <div className="campo">
            <label className="campo__rotulo" htmlFor="f-q">Buscar por título</label>
            <input ref={campoBusca} className="controle" id="f-q" type="search" placeholder="Ex.: cidade" value={texto} autoComplete="off" aria-describedby="f-q-dica" onChange={(e) => digitar(e.target.value)} />
            <span className="campo__dica" id="f-q-dica">Mostra filmes cujo título contém o texto.</span>
          </div>
          <button type="button" className="btn btn--contorno btn--sm filtros__alternar" aria-expanded={aberto} aria-controls="filtros-extra" onClick={() => setAberto((a) => !a)}>Filtrar por gênero e classificação</button>
          <div className="filtros__extra pilha" id="filtros-extra" style={{ gap: 20 }}>
            <div className="campo">
              <label className="campo__rotulo" htmlFor="f-g">Gênero</label>
              <div className="selecao"><select className="controle" id="f-g" value={g} onChange={(e) => atualizar({ g: e.target.value, p: '' })}><OpcoesGenero /></select></div>
            </div>
            <div className="campo">
              <label className="campo__rotulo" htmlFor="f-c">Classificação</label>
              <div className="selecao"><select className="controle" id="f-c" value={c} onChange={(e) => atualizar({ c: e.target.value, p: '' })}><OpcoesClassificacao /></select></div>
            </div>
            <div className="pilha" style={{ gap: 10 }}>
              <span className="t-label mudo">Classificação indicativa</span>
              <ul className="legenda">
                {(classificacoes.data ?? []).map((x) => <li key={x.id}><Selo classificacao={x} tamanho="p" /><span>{x.nome}</span></li>)}
              </ul>
            </div>
          </div>
        </aside>
        <div className="resultados" ref={resultados}>
          <div className="resultados__barra">
            <p role="status" style={{ font: 'var(--text-body-strong)' }}>{resumo}</p>
            <div className="campo" style={{ width: 280, maxWidth: '100%' }}>
              <label className="campo__rotulo" htmlFor="f-o">Ordenar por</label>
              <div className="selecao">
                <select className="controle" id="f-o" value={o} onChange={(e) => atualizar({ o: e.target.value })}>
                  {ORDENS.map(([v, r]) => <option key={v} value={v}>{r}</option>)}
                </select>
              </div>
            </div>
          </div>
          <div className="chips">
            {chips.length > 0 && <span className="t-small mudo">Filtros ativos:</span>}
            {chips.map(([k, t]) => (
              <button key={k} type="button" className="chip" aria-label={`Remover filtro ${t}`} onClick={() => atualizar({ [k]: '', p: '' })}>
                {t}<span aria-hidden="true" style={{ font: '500 16px/1 var(--font-mono)' }}>×</span>
              </button>
            ))}
          </div>
          {filmes.isError ? <ErroConsulta aoTentar={() => { void filmes.refetch() }} />
            : !filmes.data ? <Carregando texto="Carregando filmes…" />
              : total === 0 ? (
                <Vazio>
                  <h2 className="t-heading">Nenhum filme encontrado.</h2>
                  <p className="mudo" style={{ maxWidth: '52ch' }}>Nenhum título combina com a busca e os filtros escolhidos. Tente um termo mais curto ou remova um dos filtros.</p>
                  <div><button type="button" className="btn" onClick={limpar}>Limpar filtros</button></div>
                </Vazio>
              ) : (
                <>
                  <GradeFilmes filmes={filmes.data.itens} />
                  <div style={{ marginTop: 20 }}>
                    <Paginacao pagina={Math.min(p, totalPaginas)} totalPaginas={totalPaginas} totalItens={total} tamanho={POR_PAGINA} aoMudar={irParaPagina} />
                  </div>
                </>
              )}
        </div>
      </div>
    </>
  )
}
