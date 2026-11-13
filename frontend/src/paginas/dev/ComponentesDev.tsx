import { useState, type ReactNode } from 'react'
import type { FilmeResumo, Referencia } from '../../api/tipos'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Campo, CampoTexto } from '../../componentes/Campo'
import { Capa } from '../../componentes/Capa'
import { Dialogo } from '../../componentes/Dialogo'
import { GradeFilmes } from '../../componentes/GradeFilmes'
import { Marcar } from '../../componentes/Marcar'
import { Migalhas } from '../../componentes/Migalhas'
import { Nota } from '../../componentes/Nota'
import { Paginacao } from '../../componentes/Paginacao'
import { ResumoErros } from '../../componentes/ResumoErros'
import { Selecao } from '../../componentes/Selecao'
import { Selo } from '../../componentes/Selo'
import { Vazio } from '../../componentes/Vazio'
import { useTitulo } from '../../hooks/useTitulo'
import { CAPAS } from '../../utils/capas'
import { fmtDur, fmtNota, plural } from '../../utils/formatar'

const CLASSIFICACOES: Referencia[] = [
  { id: 1, nome: 'Livre' }, { id: 2, nome: '10 anos' }, { id: 3, nome: '12 anos' },
  { id: 4, nome: '14 anos' }, { id: 5, nome: '16 anos' }, { id: 6, nome: '18 anos' },
]
const [LIVRE, DEZ, DOZE, CATORZE, DEZESSEIS] = CLASSIFICACOES as [Referencia, Referencia, Referencia, Referencia, Referencia]
const FICCAO: Referencia = { id: 1, nome: 'Ficção científica' }
const DRAMA: Referencia = { id: 2, nome: 'Drama' }

// Os 10 filmes de docs/banco/filmes-demo.json; os arquivos vêm de frontend/public/capas.
const DEMO: [string, number, string, Referencia, number | null][] = [
  ['Interestelar', 2014, 'interestelar', DEZ, 8.6], ['A Viagem de Chihiro', 2001, 'a-viagem-de-chihiro', LIVRE, 9.1],
  ['Central do Brasil', 1998, 'central-do-brasil', DOZE, 8.2], ['Cidade de Deus', 2002, 'cidade-de-deus', DEZESSEIS, 8.8],
  ['O Auto da Compadecida', 2000, 'o-auto-da-compadecida', LIVRE, 8.4], ['Parasita', 2019, 'parasita', DEZESSEIS, null],
  ['Divertida Mente', 2015, 'divertida-mente', LIVRE, 7.9], ['Casablanca', 1942, 'casablanca', LIVRE, 8.7],
  ['Ainda Estou Aqui', 2024, 'ainda-estou-aqui', CATORZE, 9.0], ['O Iluminado', 1980, 'o-iluminado', DEZESSEIS, 8.0],
]
const FILMES: FilmeResumo[] = DEMO.map(([titulo, ano, arquivo, classificacao, nota], i) => ({
  id: i + 1, titulo, anoLancamento: ano, imagemUrl: `/capas/${arquivo}.jpg`, classificacao,
  generos: i % 2 ? [DRAMA] : [FICCAO, DRAMA], nota, duracaoMin: null, linkStreaming: 'https://exemplo.com/filme',
}))

function Bloco({ titulo, children, escuro }: { titulo: string, children: ReactNode, escuro?: boolean }) {
  return (
    <section className={`secao${escuro ? ' escuro' : ''}`} aria-labelledby={`dev-${titulo}`}
      style={escuro ? { background: 'var(--surface)', color: 'var(--ink)', marginTop: 'clamp(3.5rem,7vw,6rem)', paddingBottom: 'clamp(2rem,4vw,3rem)' } : undefined}>
      <div className="container pilha" style={{ gap: 20 }}>
        <h2 className="t-heading" id={`dev-${titulo}`}>{titulo}</h2>
        {children}
      </div>
    </section>
  )
}

const Linha = ({ children }: { children: ReactNode }) => <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 12 }}>{children}</div>

function Botoes() {
  return (
    <>
      <Linha>
        <button className="btn" type="button">Principal</button>
        <button className="btn btn--secundario" type="button">Assistir agora</button>
        <button className="btn btn--contorno" type="button">Contorno</button>
        <button className="btn btn--perigo" type="button">Sim, excluir</button>
        <button className="btn btn--sm" type="button">Pequeno</button>
        <button className="btn btn--lg" type="button">Grande</button>
        <button className="link-botao" type="button">Link-botão</button>
      </Linha>
      <Linha>
        <button className="btn" type="button" disabled>Desabilitado</button>
        <button className="btn btn--secundario" type="button" disabled>Desabilitado</button>
        <button className="btn btn--contorno" type="button" disabled>Desabilitado</button>
      </Linha>
    </>
  )
}

export default function ComponentesDev() {
  useTitulo('Componentes (dev)')
  const { avisar } = useAvisos()
  const [dialogo, setDialogo] = useState(false)
  const [resultado, setResultado] = useState('')
  const [chip, setChip] = useState(true)
  const [segmento, setSegmento] = useState('titulo')
  const [pagina, setPagina] = useState(1)
  const [mostrarErros, setMostrarErros] = useState(true)

  return (
    <>
      <section className="cab-pagina">
        <div className="cab-pagina__forma" aria-hidden="true" />
        <div className="container">
          <Migalhas itens={[{ texto: 'Início', para: '/' }, { texto: 'Componentes (dev)' }]} />
          <h1>Componentes</h1>
          <p className="mudo" style={{ maxWidth: '65ch' }}>Vitrine só de desenvolvimento. Compare com o protótipo em <span className="t-code">docs/prototipo</span>.</p>
        </div>
      </section>

      <Bloco titulo="Tipografia">
        <p className="t-display-xl">Display XL</p>
        <p className="t-display-lg">Display LG</p>
        <p className="t-heading">Heading</p>
        <p className="t-subheading">Subheading</p>
        <p className="t-body-lg">Corpo grande: ache o filme certo em poucos cliques.</p>
        <p>Corpo: busque, filtre por gênero e classificação e vá direto ao streaming.</p>
        <p className="t-small mudo">Pequeno e mudo · {fmtNota(8.5)} · {fmtDur(125)} · {plural(2, 'filme', 'filmes')}</p>
        <p className="rotulo t-label">Rótulo</p>
        <p className="t-code">Código · IBM Plex Mono</p>
      </Bloco>

      <Bloco titulo="Botões">
        <Botoes />
      </Bloco>
      <Bloco titulo="Botões sobre fundo escuro" escuro>
        <Botoes />
      </Bloco>

      <Bloco titulo="Campos">
        <form className="pilha" style={{ gap: 18, maxWidth: 480 }} onSubmit={(e) => e.preventDefault()} noValidate>
          <Campo id="dev-titulo" rotulo="Título" placeholder="Ex.: Interestelar" dica="Até 150 caracteres." />
          <Campo id="dev-ano" rotulo="Ano de lançamento" inputMode="numeric" defaultValue="3000" erro="Use um ano entre 1888 e 2027." />
          <Campo id="dev-link" rotulo="Link do streaming" type="url" autoComplete="url" placeholder="https://" />
          <Selecao id="dev-classif" rotulo="Classificação">
            {CLASSIFICACOES.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </Selecao>
          <Selecao id="dev-genero" rotulo="Gênero" erro="Escolha um gênero.">
            <option value="">Selecione</option>
            <option>Drama</option>
          </Selecao>
          <CampoTexto id="dev-sinopse" rotulo="Sinopse" placeholder="Conte a história em poucas linhas." />
          <Marcar>Ficção científica</Marcar>
          <Marcar defaultChecked>Drama</Marcar>
          <Marcar disabled>Documentário (indisponível)</Marcar>
        </form>
      </Bloco>

      <Bloco titulo="Resumo de erros">
        <button className="btn btn--contorno btn--sm" type="button" onClick={() => setMostrarErros((m) => !m)} style={{ alignSelf: 'flex-start' }}>
          {mostrarErros ? 'Ocultar' : 'Mostrar'} resumo
        </button>
        <ResumoErros erros={mostrarErros ? [
          { id: 'dev-ano', mensagem: 'Use um ano entre 1888 e 2027.' },
          { id: 'dev-genero', mensagem: 'Escolha um gênero.' },
        ] : []} />
      </Bloco>

      <Bloco titulo="Etiquetas, chips e segmentos">
        <Linha>
          <span className="etiqueta">Administração</span>
          <span className="selo-texto">Padrão</span>
          <span className="selo-texto selo-texto--positivo">Publicado</span>
          <span className="selo-texto selo-texto--ambar">Destaque</span>
        </Linha>
        <div className="chips">
          <button type="button" className="chip" aria-pressed={chip} onClick={() => setChip((c) => !c)}>Drama <span className="chip__qtd">6</span></button>
          <button type="button" className="chip" aria-pressed="false">Animação <span className="chip__qtd">2</span></button>
          <button type="button" className="chip">Comédia</button>
        </div>
        <div className="segmentos" role="group" aria-label="Ordenar por">
          {[['titulo', 'Título'], ['nota', 'Nota'], ['ano', 'Ano']].map(([v, r]) => (
            <button key={v} type="button" aria-pressed={segmento === v} onClick={() => setSegmento(v as string)}>{r}</button>
          ))}
        </div>
      </Bloco>

      <Bloco titulo="Selos de classificação e notas">
        {(['p', undefined, 'g'] as const).map((t) => (
          <Linha key={t ?? 'm'}>{CLASSIFICACOES.map((c) => <Selo key={c.id} classificacao={c} tamanho={t} />)}<Selo classificacao={null} tamanho={t} /></Linha>
        ))}
        <Linha><Nota valor={8.6} /><Nota valor={3} /><Nota valor={null} /></Linha>
      </Bloco>

      <Bloco titulo="Cartões e grade de filmes">
        <GradeFilmes filmes={FILMES.slice(0, 5)} />
      </Bloco>

      <Bloco titulo="Paginação">
        <Paginacao pagina={pagina} totalPaginas={3} totalItens={20} tamanho={8} aoMudar={setPagina} />
      </Bloco>

      <Bloco titulo="Estado vazio">
        <Vazio>
          <h2 className="t-heading">Nenhum filme encontrado.</h2>
          <p className="mudo" style={{ maxWidth: '52ch' }}>Nenhum título combina com a busca e os filtros escolhidos. Tente um termo mais curto ou remova um dos filtros.</p>
          <button type="button" className="btn">Limpar filtros</button>
        </Vazio>
      </Bloco>

      <Bloco titulo="Avisos e diálogo">
        <Linha>
          <button type="button" className="btn btn--contorno" onClick={() => avisar('positivo', 'Sucesso', 'Filme salvo.')}>Aviso de sucesso</button>
          <button type="button" className="btn btn--contorno" onClick={() => avisar('negativo', 'Erro', 'Não foi possível salvar. Tente de novo.')}>Aviso de erro</button>
          <button type="button" className="btn btn--contorno" onClick={() => avisar('neutro', 'Aviso', 'Sua sessão expirou por inatividade.')}>Aviso neutro</button>
          <button type="button" className="btn btn--perigo" onClick={() => setDialogo(true)}>Excluir filme…</button>
        </Linha>
        {resultado && <p className="t-small mudo" role="status">Resultado do diálogo: {resultado}</p>}
        {dialogo && (
          <Dialogo titulo="Excluir filme?" texto={<><strong>Interestelar</strong> será removido. Esta ação não pode ser desfeita.</>}
            botoes={[{ rotulo: 'Sim, excluir', classe: 'btn--perigo', valor: 'excluir' }, { rotulo: 'Cancelar', classe: 'btn--contorno', valor: 'cancelar' }]}
            aoEscolher={(v) => { setDialogo(false); setResultado(v ?? 'fechado com Esc') }} />
        )}
      </Bloco>

      <Bloco titulo="Capas geométricas (16)">
        <ul className="grade-filmes" style={{ gridTemplateColumns: 'repeat(auto-fill,minmax(min(130px,40%),1fr))' }}>
          {CAPAS.map((_, i) => <li key={i}><Capa id={i + 1} titulo={`Filme ${i + 1}`} /></li>)}
        </ul>
      </Bloco>

      <Bloco titulo="Capas reais (frontend/public/capas)">
        <p className="mudo t-small">Sem o arquivo, a capa geométrica com o título continua visível. Veja <span className="t-code">docs/CAPAS_E_LINKS.md</span>.</p>
        <ul className="grade-filmes" style={{ gridTemplateColumns: 'repeat(auto-fill,minmax(min(130px,40%),1fr))' }}>
          {FILMES.map((f) => <li key={f.id}><Capa id={f.id} titulo={f.titulo} imagemUrl={f.imagemUrl} /></li>)}
        </ul>
      </Bloco>
    </>
  )
}
