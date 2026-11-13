import { Link } from 'react-router'
import { useTitulo } from '../../hooks/useTitulo'

function Item({ texto, quadrado }: { texto: string, quadrado?: boolean }) {
  return (
    <li style={{ display: 'flex', gap: 12, padding: '12px 0', borderTop: '1px solid var(--line)' }}>
      <span aria-hidden="true" style={{ flex: 'none', width: 8, height: 8, marginTop: 9, background: '#11242f', borderRadius: quadrado ? undefined : '50%' }} />
      {texto}
    </li>
  )
}

const GRADE_420 = { display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(420px,100%),1fr))' } as const
const SEM_LISTA = { margin: 0, padding: 0, listStyle: 'none' } as const

const FUTURO = ['Cadastro de usuários comuns', 'Favoritos e “assistir depois”', 'Avaliações e comentários', 'Recomendações personalizadas', 'Integração com APIs de filmes', 'Estatísticas de acesso']

export default function Sobre() {
  useTitulo('Sobre o projeto')
  return (
    <>
      <section className="container" style={{ position: 'relative', paddingTop: 'clamp(48px,6vw,88px)', paddingBottom: 'clamp(40px,5vw,64px)' }} aria-labelledby="titulo-sobre">
        <div aria-hidden="true" style={{ position: 'absolute', right: -60, top: 40, width: 300, height: 300, borderRadius: '50%', border: '30px solid #fff' }} />
        <div className="pilha" style={{ gap: 20, position: 'relative' }}>
          <span className="t-label rotulo">Sobre o projeto</span>
          <h1 id="titulo-sobre" className="t-display-xl" style={{ fontSize: 'clamp(36px,4.8vw,60px)', lineHeight: 1.05, maxWidth: '18ch' }}>Um guia para escolher o que assistir</h1>
          <p className="t-body-lg mudo" style={{ maxWidth: '60ch' }}>O CineGuia é um catálogo web de filmes. Você filtra por gênero e classificação, lê a sinopse e vai direto ao streaming onde o filme está disponível.</p>
        </div>
      </section>
      <section className="container" aria-label="Problema e objetivo" style={{ ...GRADE_420, gap: 24 }}>
        <article className="pilha" style={{ gap: 14, padding: 'clamp(28px,4vw,44px)', background: '#fff', border: '1px solid var(--line)', borderRadius: '0 0 0 96px' }}>
          <span aria-hidden="true" style={{ width: 48, height: 48, borderRadius: '50%', border: '8px solid #11242f' }} />
          <span className="t-label mudo">O problema</span><h2 className="t-heading">Escolher o filme demora</h2>
          <p className="mudo">As opções ficam espalhadas entre várias plataformas, e passar de uma para outra procurando algo para ver toma tempo.</p>
        </article>
        <article className="pilha escuro" style={{ position: 'relative', overflow: 'hidden', gap: 14, padding: 'clamp(28px,4vw,44px)', background: '#11242f', color: 'var(--ink)', borderRadius: '0 96px 0 0' }}>
          <div aria-hidden="true" style={{ position: 'absolute', right: -60, bottom: -60, width: 200, height: 200, borderRadius: '50%', background: '#1c3a49' }} />
          <span aria-hidden="true" style={{ position: 'relative', width: 44, height: 44, background: '#e3a21a' }} />
          <span className="t-label mudo" style={{ position: 'relative' }}>O objetivo</span><h2 className="t-heading" style={{ position: 'relative' }}>Encontrar e assistir num só lugar</h2>
          <p className="mudo" style={{ position: 'relative' }}>Reunir os filmes num catálogo com busca, filtros por gênero e classificação, sinopse e um link direto para assistir.</p>
        </article>
      </section>
      <section className="container secao" aria-labelledby="titulo-perfis">
        <div className="secao__cab"><div><span className="t-label rotulo">Quem usa</span><h2 id="titulo-perfis">Dois perfis, cada um com seu papel</h2></div></div>
        <div style={{ ...GRADE_420, gap: 24 }}>
          <div className="pilha cartao" style={{ gap: 16, padding: 32 }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 16 }}><h3 className="t-heading">Visitante</h3><span className="selo-texto selo-texto--positivo">Sem login</span></div>
            <p className="mudo">Qualquer pessoa que queira descobrir um filme para ver.</p>
            <ul style={SEM_LISTA}>
              {['Navegar pelo catálogo e pelos gêneros', 'Buscar por título, filtrar e ordenar', 'Ver os detalhes de cada filme', 'Abrir o link de streaming'].map((t) => <Item key={t} texto={t} />)}
            </ul>
          </div>
          <div className="pilha" style={{ gap: 16, padding: 32, background: 'var(--ambar-suave)', borderRadius: '0 0 96px 0' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 16 }}><h3 className="t-heading">Administrador</h3><span className="selo-texto">Login obrigatório</span></div>
            <p className="mudo">A equipe do cineclube que mantém o catálogo atualizado.</p>
            <ul style={SEM_LISTA}>
              {['Tudo o que o visitante faz', 'Cadastrar, editar e excluir filmes', 'Gerenciar gêneros e classificações', 'Enviar a capa ou informar a URL da imagem'].map((t) => <Item key={t} texto={t} quadrado />)}
            </ul>
          </div>
        </div>
      </section>
      <section className="container secao" aria-labelledby="titulo-qual">
        <div className="secao__cab"><div><span className="t-label rotulo">Segurança e qualidade</span><h2 id="titulo-qual">Feito para funcionar bem em qualquer tela</h2></div></div>
        <ul style={{ ...SEM_LISTA, display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(260px,100%),1fr))', gap: 16 }}>
          <li className="pilha cartao" style={{ gap: 12, borderRadius: '0 0 0 32px' }}><span aria-hidden="true" style={{ width: 32, height: 32, borderRadius: '50%', border: '6px solid var(--accent)' }} /><span className="t-subheading">Conexão protegida</span><span className="t-small mudo">Todas as páginas usam HTTPS, e as rotas de administração só abrem com login.</span></li>
          <li className="pilha cartao" style={{ gap: 12 }}><span aria-hidden="true" style={{ width: 28, height: 28, background: '#11242f' }} /><span className="t-subheading">Senhas criptografadas</span><span className="t-small mudo">As senhas ficam guardadas como hash, nunca em texto puro.</span></li>
          <li className="pilha cartao" style={{ gap: 12 }}><span aria-hidden="true" style={{ width: 0, height: 0, borderLeft: '16px solid transparent', borderRight: '16px solid transparent', borderBottom: '28px solid var(--petroleo)' }} /><span className="t-subheading">Dados conferidos</span><span className="t-small mudo">Tudo o que é enviado passa por validação, o que protege contra ataques como SQL Injection e XSS.</span></li>
          <li className="pilha cartao" style={{ gap: 12, borderRadius: '0 32px 0 0' }}><span aria-hidden="true" style={{ width: 32, height: 16, marginTop: 16, borderRadius: '32px 32px 0 0', background: 'var(--salvia)' }} /><span className="t-subheading">Celular, tablet e computador</span><span className="t-small mudo">Funciona nas versões atuais do Chrome, Firefox, Edge e Safari, com páginas leves.</span></li>
        </ul>
      </section>
      <section className="container secao" aria-labelledby="titulo-futuro" style={{ ...GRADE_420, gap: '32px 64px', alignItems: 'start', paddingBottom: 'clamp(56px,7vw,88px)' }}>
        <div className="pilha" style={{ gap: 12 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}><h2 id="titulo-futuro" className="t-heading">Próximas versões</h2><span className="etiqueta">Em breve</span></div>
          <p className="mudo">Para manter a primeira versão simples, estas funções ficaram para depois.</p>
        </div>
        <ul style={{ ...SEM_LISTA, display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(240px,100%),1fr))', gap: 12 }}>
          {FUTURO.map((t) => (
            <li key={t} style={{ display: 'flex', alignItems: 'center', gap: 14, padding: '16px 20px', border: '1px dashed var(--ink-muted)' }}>
              <span aria-hidden="true" style={{ flex: 'none', width: 14, height: 14, borderRadius: '50%', border: '2px dashed var(--ink-muted)' }} />{t}
            </li>
          ))}
        </ul>
      </section>
      <section className="escuro" style={{ position: 'relative', overflow: 'hidden', background: '#1c3a49', color: 'var(--ink)', padding: 'clamp(48px,6vw,72px) 0' }} aria-labelledby="titulo-djvi">
        <div aria-hidden="true" style={{ position: 'absolute', left: -100, bottom: -140, width: 320, height: 320, borderRadius: '50%', border: '30px solid #2c5566' }} />
        <div className="container" style={{ position: 'relative', display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: '32px 56px' }}>
          <img src="/djvi-logo-reversa.svg" width="120" height="93" alt="DJVI Sistemas Web" style={{ maxWidth: '100%', height: 'auto' }} />
          <div className="pilha" style={{ flex: '1 1 420px', gap: 10 }}>
            <h2 id="titulo-djvi" className="t-heading">Um sistema da DJVI Sistemas Web</h2>
            <p className="mudo" style={{ maxWidth: '64ch' }}>O CineGuia é o primeiro sistema pronto da DJVI, empresa formada por Dayvid, João Marcos, Vitor e Isabella. Ele foi pensado para cineclubes, cinemas independentes e festivais.</p>
            <p className="t-small mudo" style={{ maxWidth: '64ch' }}>Capas e dados de referência do TMDB. This product uses the TMDB API but is not endorsed or certified by TMDB.</p>
          </div>
          <Link className="btn btn--secundario" to="/filmes">Explorar o catálogo</Link>
        </div>
      </section>
    </>
  )
}
