import { Link, useParams } from 'react-router'
import { useClassificacoes } from '../../api/classificacoes'
import { ErroApi } from '../../api/cliente'
import { useFilme, useRelacionados } from '../../api/filmes'
import { Capa } from '../../componentes/Capa'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { GradeFilmes } from '../../componentes/GradeFilmes'
import { Selo } from '../../componentes/Selo'
import { useTitulo } from '../../hooks/useTitulo'
import { urlSegura } from '../../utils/capas'
import { dominioDe, fmtDur, fmtNota } from '../../utils/formatar'
import NaoEncontrada from './NaoEncontrada'

const SEM_FILME = 'Este filme não está no catálogo. Ele pode ter sido excluído.'

export default function Filme() {
  const id = Number(useParams().id)
  const valido = Number.isInteger(id) && id > 0
  const filme = useFilme(valido ? id : 0)
  const relacionados = useRelacionados(valido ? id : 0)
  const classificacoes = useClassificacoes()
  const f = filme.data
  useTitulo(f?.titulo ?? (filme.isLoading ? 'Carregando' : undefined))

  if (!valido || (filme.error instanceof ErroApi && filme.error.status === 404)) return <NaoEncontrada mensagem={SEM_FILME} />
  if (filme.isError) return <div className="container secao"><ErroConsulta aoTentar={() => { void filme.refetch() }} /></div>
  // Espera também os parecidos: a seção entrando depois empurraria o rodapé (CLS).
  if (!f || relacionados.isPending) return <div className="container" style={{ minHeight: '100svh' }}><Carregando texto="Carregando filme…" /></div>

  const link = urlSegura(f.linkStreaming) ?? '#'
  const dominio = dominioDe(f.linkStreaming)
  const descricao = classificacoes.data?.find((x) => x.id === f.classificacao.id)?.descricao
  const parecidos = relacionados.data ?? []
  const temNota = f.nota != null

  return (
    <article aria-labelledby="titulo-filme">
      <section className="detalhe escuro">
        <div className="detalhe__forma" aria-hidden="true" />
        <div className="container" style={{ position: 'relative' }}>
          <nav className="migalhas" aria-label="Você está em">
            <Link to="/">Início</Link><span aria-hidden="true">/</span><Link to="/filmes">Catálogo</Link><span aria-hidden="true">/</span><span aria-current="page">{f.titulo}</span>
          </nav>
          <div className="detalhe__grade">
            <div className="detalhe__capa">
              <span className="sr-only">Capa do filme {f.titulo}</span>
              <Capa id={f.id} titulo={f.titulo} imagemUrl={f.imagemUrl} prioritaria />
            </div>
            <div className="detalhe__dados">
              <div className="pilha" style={{ gap: 14 }}>
                <span className="t-label rotulo">{f.generos.map((g) => g.nome).join(' · ') || 'Sem gênero'}</span>
                <h1 id="titulo-filme">{f.titulo}</h1>
              </div>
              <dl className="fatos">
                <div><dt className="t-label mudo">Ano</dt><dd>{f.anoLancamento}</dd></div>
                <div><dt className="t-label mudo">Duração</dt><dd>{f.duracaoMin ? fmtDur(f.duracaoMin) : '—'}</dd></div>
                <div><dt className="t-label mudo">Classificação</dt><dd style={{ font: 'var(--text-body-strong)' }}><Selo classificacao={f.classificacao} /><span aria-hidden="true">{f.classificacao.nome}</span></dd></div>
                <div>
                  <dt className="t-label mudo">Nota</dt>
                  <dd>
                    {temNota ? (
                      <>
                        {fmtNota(f.nota)}<span className="t-small mudo">de 10</span>
                        <span className="nota__barra" aria-hidden="true" style={{ background: '#2d4653' }}><span style={{ width: `${Number(f.nota) * 10}%` }} /></span>
                      </>
                    ) : <span className="t-small mudo">Sem nota</span>}
                  </dd>
                </div>
              </dl>
              <div className="pilha" style={{ gap: 10, maxWidth: '62ch' }}>
                <h2 className="t-subheading">Sinopse</h2>
                <p className="t-body-lg mudo">{f.sinopse}</p>
              </div>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }} aria-label="Gêneros">
                {f.generos.map((g) => <Link key={g.id} className="etiqueta" to={`/generos/${g.id}`}>{g.nome}</Link>)}
              </div>
              <div className="assistir">
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 16 }}>
                  <a className="btn btn--secundario btn--lg" href={link} target="_blank" rel="noopener noreferrer">Assistir agora<span className="sr-only"> (abre em uma nova aba)</span></a>
                  <Link className="btn btn--contorno btn--lg" to="/filmes">Voltar ao catálogo</Link>
                </div>
                <span className="t-small mudo">Abre o filme em <span className="t-code" style={{ color: 'var(--ink)' }}>{f.plataforma || dominio || 'outra plataforma'}</span> em uma nova aba. Pode ser preciso ter assinatura da plataforma.</span>
              </div>
            </div>
          </div>
        </div>
      </section>
      <section className="container secao" aria-labelledby="titulo-ficha" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(320px,100%),1fr))', gap: '32px 64px' }}>
        <div className="pilha" style={{ gap: 12 }}>
          <span className="t-label rotulo">Ficha técnica</span>
          <h2 id="titulo-ficha" className="t-heading">Tudo sobre o filme</h2>
          <p className="mudo">Dados cadastrados pela equipe do CineGuia.</p>
        </div>
        <dl className="ficha">
          <div><dt>Título</dt><dd>{f.titulo}</dd></div>
          <div><dt>Ano de lançamento</dt><dd>{f.anoLancamento}</dd></div>
          <div><dt>Duração</dt><dd>{f.duracaoMin ? `${f.duracaoMin} minutos` : 'Não informada'}</dd></div>
          <div>
            <dt>Gêneros</dt>
            <dd>{f.generos.map((g, i) => <span key={g.id}>{i > 0 && ', '}<Link to={`/generos/${g.id}`}>{g.nome}</Link></span>)}</dd>
          </div>
          <div><dt>Classificação</dt><dd>{f.classificacao.nome}{descricao ? ` · ${descricao}` : ''}</dd></div>
          <div><dt>Nota</dt><dd>{temNota ? `${fmtNota(f.nota)} de 10` : 'Sem nota'}</dd></div>
          <div>
            <dt>Onde assistir</dt>
            <dd><a className="t-code" href={link} target="_blank" rel="noopener noreferrer">{f.linkStreaming.replace(/^https?:\/\//, '')}<span className="sr-only"> (abre em uma nova aba)</span></a>{f.plataforma ? ` · ${f.plataforma}` : ''}</dd>
          </div>
        </dl>
      </section>
      {parecidos.length > 0 ? (
        <section className="container secao" style={{ paddingBottom: 'clamp(64px,7vw,96px)' }} aria-labelledby="titulo-rel">
          <div className="secao__cab">
            <div><span className="t-label rotulo">Você também pode gostar</span><h2 id="titulo-rel" style={{ font: 'var(--text-heading)' }}>Filmes parecidos</h2></div>
          </div>
          <GradeFilmes filmes={parecidos} />
        </section>
      ) : <div style={{ height: 64 }} />}
    </article>
  )
}
