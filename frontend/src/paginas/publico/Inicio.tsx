import { type FormEvent, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { useFilmes } from '../../api/filmes'
import { useGeneros } from '../../api/generos'
import { Capa } from '../../componentes/Capa'
import { ErroConsulta } from '../../componentes/EstadoConsulta'
import { GradeFilmes } from '../../componentes/GradeFilmes'
import { OpcoesClassificacao, OpcoesGenero } from '../../componentes/Opcoes'
import { useTitulo } from '../../hooks/useTitulo'
import { plural } from '../../utils/formatar'

// Cor do fundo, do texto, da forma e raio da forma de cada atalho (protótipo, linha 697).
const ESTILOS_ATALHO = [
  ['#11242f', '#f3f5f4', '#e3a21a', '0'], ['#ffffff', '#11242f', '#2c5566', '50%'],
  ['#fbf1dc', '#11242f', '#e3a21a', '50%'], ['#2c5566', '#f3f5f4', '#fbf1dc', '0'],
  ['#ffffff', '#11242f', '#c9d6d3', '0'], ['#c9d6d3', '#11242f', '#2c5566', '50%'],
  ['#1c3a49', '#f3f5f4', '#e3a21a', '50%'], ['#e3a21a', '#11242f', '#f3f5f4', '0'],
] as const

const POSICOES = [['0%', '14%'], ['29%', '4%'], ['56%', '26%']] as const

export default function Inicio() {
  useTitulo()
  const navigate = useNavigate()
  const [q, setQ] = useState('')
  const [g, setG] = useState('')
  const [c, setC] = useState('')
  const destaques = useFilmes({ ordem: 'nota', tamanho: 5 })
  const generos = useGeneros()

  const atalhos = (generos.data ?? [])
    .filter((x) => x.qtdFilmes > 0)
    .sort((a, b) => b.qtdFilmes - a.qtdFilmes || a.nome.localeCompare(b.nome, 'pt-BR'))
    .slice(0, 8)
  const filmes = destaques.data?.itens ?? []

  function buscar(e: FormEvent) {
    e.preventDefault()
    const p = new URLSearchParams()
    if (q.trim()) p.set('q', q.trim())
    if (g) p.set('g', g)
    if (c) p.set('c', c)
    void navigate('/filmes' + (p.size ? `?${p}` : ''))
  }

  return (
    <>
      <section className="hero escuro" aria-labelledby="titulo-inicio">
        <div className="hero__forma1" aria-hidden="true" /><div className="hero__forma2" aria-hidden="true" />
        <div className="container hero__grade">
          <div className="pilha" style={{ gap: 28 }}>
            <span className="t-label rotulo">Catálogo de filmes · sem cadastro</span>
            <h1 id="titulo-inicio">Ache o filme certo em poucos cliques.</h1>
            <p className="t-body-lg mudo" style={{ maxWidth: '48ch' }}>Busque pelo título, filtre por gênero e classificação, leia a sinopse e vá direto para a plataforma onde o filme está disponível.</p>
            <form className="busca-hero" role="search" aria-label="Buscar filmes" onSubmit={buscar}>
              <div className="campo">
                <label className="campo__rotulo" htmlFor="h-q">Buscar por título</label>
                <input className="controle" id="h-q" name="q" type="search" placeholder="Ex.: Interestelar" autoComplete="off" value={q} onChange={(e) => setQ(e.target.value)} />
              </div>
              <div className="busca-hero__linha">
                <div className="campo">
                  <label className="campo__rotulo" htmlFor="h-g">Gênero</label>
                  <div className="selecao"><select className="controle" id="h-g" name="g" value={g} onChange={(e) => setG(e.target.value)}><OpcoesGenero /></select></div>
                </div>
                <div className="campo">
                  <label className="campo__rotulo" htmlFor="h-c">Classificação</label>
                  <div className="selecao"><select className="controle" id="h-c" name="c" value={c} onChange={(e) => setC(e.target.value)}><OpcoesClassificacao /></select></div>
                </div>
                <button className="btn" type="submit">Buscar filmes</button>
              </div>
            </form>
          </div>
          <div className="composicao">
            <div aria-hidden="true" style={{ position: 'absolute', right: '4%', top: '2%', width: '15%', aspectRatio: '1', background: '#e3a21a' }} />
            <div aria-hidden="true" style={{ position: 'absolute', left: '6%', bottom: '4%', width: '22%', aspectRatio: '1', borderRadius: '50%', border: '10px solid #c9d6d3' }} />
            {filmes.slice(0, 3).map((f, i) => (
              <Link key={f.id} className="composicao__capa" to={`/filmes/${f.id}`} style={{ left: POSICOES[i]?.[0], top: POSICOES[i]?.[1] }} aria-label={`Ver ${f.titulo}`}>
                <Capa id={f.id} titulo={f.titulo} imagemUrl={f.imagemUrl} />
              </Link>
            ))}
          </div>
        </div>
      </section>

      <section className="container secao" aria-labelledby="titulo-passos">
        <div className="secao__cab"><div><span className="t-label rotulo">Como funciona</span><h2 id="titulo-passos">Três passos até o play</h2></div></div>
        <ol className="passos">
          <li><span className="num" style={{ borderRadius: '50%', border: '3px solid #11242f' }}>1</span><span className="t-subheading">Busque ou filtre</span><span className="mudo">Digite parte do título ou escolha um gênero e uma classificação. Dá para usar os três ao mesmo tempo.</span></li>
          <li><span className="num" style={{ background: '#11242f', color: '#f3f5f4' }}>2</span><span className="t-subheading">Leia a sinopse</span><span className="mudo">Na página do filme você vê a capa, a sinopse, o ano, a duração, a classificação e a nota.</span></li>
          <li><span className="num" style={{ borderRadius: '50%', background: 'var(--accent)' }}>3</span><span className="t-subheading">Clique em Assistir agora</span><span className="mudo">O botão abre o filme na plataforma de streaming em que ele está disponível.</span></li>
        </ol>
      </section>

      <section className="container secao" aria-labelledby="titulo-generos">
        <div className="secao__cab">
          <div><span className="t-label rotulo">Atalhos</span><h2 id="titulo-generos">Comece por um gênero</h2></div>
          <Link to="/generos" className="t-body" style={{ fontWeight: 600, padding: '10px 0' }}>Ver todos os gêneros</Link>
        </div>
        <ul className="atalhos">
          {atalhos.map((x, i) => {
            const [fundo, texto, forma, raio] = ESTILOS_ATALHO[i % ESTILOS_ATALHO.length] ?? []
            return (
              <li key={x.id}>
                <Link className="atalho" to={`/generos/${x.id}`} style={{ background: fundo, color: texto }}>
                  <span className="atalho__forma" aria-hidden="true" style={{ background: forma, borderRadius: raio }} />
                  <span className="t-label" style={{ position: 'relative' }}>{plural(x.qtdFilmes, 'filme', 'filmes')}</span>
                  <span className="t-subheading" style={{ position: 'relative' }}>{x.nome}</span>
                </Link>
              </li>
            )
          })}
        </ul>
      </section>

      <section className="container secao" aria-labelledby="titulo-destaques">
        <div className="secao__cab">
          <div><span className="t-label rotulo">Destaques</span><h2 id="titulo-destaques">Os mais bem avaliados</h2></div>
          <Link className="btn btn--contorno" to="/filmes?o=nota">Ver catálogo completo</Link>
        </div>
        {destaques.isError ? <ErroConsulta aoTentar={() => { void destaques.refetch() }} /> : <GradeFilmes filmes={filmes} />}
      </section>

      <section className="container secao" style={{ paddingBottom: 'clamp(64px,7vw,96px)' }} aria-label="Para o visitante">
        <div className="faixa-ambar">
          <div aria-hidden="true" style={{ position: 'absolute', right: '10%', top: -70, width: 180, height: 180, borderRadius: '50%', border: '18px solid #11242f', opacity: 0.12 }} />
          <div className="pilha" style={{ gap: 10, position: 'relative' }}>
            <span className="t-label" style={{ color: '#3d3010' }}>Para o visitante</span>
            <p className="t-heading" style={{ fontSize: 'clamp(24px,2.6vw,32px)', lineHeight: 1.15 }}>Você navega, busca e assiste sem criar conta.</p>
          </div>
          <div className="pilha" style={{ gap: 16, alignItems: 'flex-start', position: 'relative' }}>
            <p style={{ color: '#3d3010' }}>Só os administradores do cineclube entram com e-mail e senha, para manter o catálogo atualizado.</p>
            <Link className="btn" to="/filmes">Explorar o catálogo</Link>
          </div>
        </div>
      </section>
    </>
  )
}
