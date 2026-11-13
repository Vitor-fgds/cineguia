import { Link, useParams, useSearchParams } from 'react-router'
import { ErroApi } from '../../api/cliente'
import { useFilmes } from '../../api/filmes'
import { useGenero, useGeneros } from '../../api/generos'
import type { Ordem } from '../../api/tipos'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { GradeFilmes } from '../../componentes/GradeFilmes'
import { Vazio } from '../../componentes/Vazio'
import { useTitulo } from '../../hooks/useTitulo'
import { plural } from '../../utils/formatar'
import NaoEncontrada from './NaoEncontrada'

const ORDENS_GENERO: ReadonlyArray<readonly [Ordem, string]> = [
  ['nota', 'Nota (maior primeiro)'],
  ['titulo', 'Título (A a Z)'],
  ['ano', 'Ano de lançamento (mais recente)'],
]

export default function Genero() {
  const id = Number(useParams().id)
  const valido = Number.isInteger(id) && id > 0
  const [params, setParams] = useSearchParams()
  const pedida = params.get('o')
  const ordem = (ORDENS_GENERO.some(([v]) => v === pedida) ? pedida : 'nota') as Ordem

  const genero = useGenero(valido ? id : 0)
  const todos = useGeneros()
  const filmes = useFilmes({ genero: valido ? id : undefined, ordem, tamanho: 50 })
  const g = genero.data
  useTitulo(g?.nome)

  if (!valido || (genero.error instanceof ErroApi && genero.error.status === 404)) return <NaoEncontrada mensagem="Este gênero não existe mais." />
  if (genero.isError) return <div className="container secao"><ErroConsulta aoTentar={() => { void genero.refetch() }} /></div>
  if (!g) return <div className="container"><Carregando /></div>

  const lista = filmes.data?.itens ?? []
  const quantidade = g.qtdFilmes
  const ordenados = [...(todos.data ?? [])].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'))

  function trocarOrdem(nova: string) {
    const novo = new URLSearchParams(params)
    if (nova === 'nota') novo.delete('o'); else novo.set('o', nova)
    setParams(novo)
  }

  return (
    <>
      <section className="faixa-genero" aria-labelledby="titulo-genero">
        <div aria-hidden="true" style={{ position: 'absolute', right: '8%', top: -90, width: 300, height: 300, borderRadius: '50%', border: '36px solid #11242f', opacity: 0.14 }} />
        <div className="faixa-genero__quadrado" aria-hidden="true" style={{ position: 'absolute', right: 'calc(8% + 280px)', bottom: 32, width: 44, height: 44, background: '#11242f' }} />
        <div className="container" style={{ position: 'relative' }}>
          <nav className="migalhas" aria-label="Você está em">
            <Link to="/">Início</Link><span aria-hidden="true">/</span><span>Gêneros</span><span aria-hidden="true">/</span><span aria-current="page">{g.nome}</span>
          </nav>
          <p className="t-label" style={{ color: '#3d3010', marginTop: 14 }}>Gênero · {plural(quantidade, 'filme', 'filmes')}</p>
          <h1 id="titulo-genero">{g.nome}</h1>
        </div>
      </section>
      <nav className="barra-generos" aria-label="Escolher outro gênero">
        <div className="container chips">
          {ordenados.map((x) => (
            <Link key={x.id} className="chip" to={`/generos/${x.id}`} aria-current={x.id === g.id ? 'page' : undefined}>
              {x.nome}<span className="chip__qtd">{x.qtdFilmes}</span>
            </Link>
          ))}
        </div>
      </nav>
      <section className="container" style={{ paddingTop: 'clamp(28px,4vw,48px)', paddingBottom: 'clamp(64px,7vw,96px)' }} aria-label="Filmes do gênero">
        <div className="resultados__barra" style={{ marginBottom: 24 }}>
          <p role="status" style={{ font: 'var(--text-body-strong)' }}>{quantidade ? `${plural(quantidade, 'filme', 'filmes')} de ${g.nome}` : 'Nenhum filme neste gênero'}</p>
          <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'flex-end', gap: 16 }}>
            <div className="campo" style={{ width: 260, maxWidth: '100%' }}>
              <label className="campo__rotulo" htmlFor="g-o">Ordenar por</label>
              <div className="selecao">
                <select className="controle" id="g-o" value={ordem} onChange={(e) => trocarOrdem(e.target.value)}>
                  {ORDENS_GENERO.map(([v, r]) => <option key={v} value={v}>{r}</option>)}
                </select>
              </div>
            </div>
            <Link className="btn btn--contorno" to={`/filmes?g=${g.id}`}>Combinar com outros filtros</Link>
          </div>
        </div>
        {filmes.isError ? <ErroConsulta aoTentar={() => { void filmes.refetch() }} />
          : quantidade === 0 ? (
            <Vazio>
              <h2 className="t-heading">Ainda não há filmes neste gênero.</h2>
              <p className="mudo">Escolha outro gênero acima ou veja o catálogo completo.</p>
              <div><Link className="btn" to="/filmes">Ver o catálogo</Link></div>
            </Vazio>
          ) : !filmes.data ? <Carregando texto="Carregando filmes…" /> : <GradeFilmes filmes={lista} />}
      </section>
    </>
  )
}
