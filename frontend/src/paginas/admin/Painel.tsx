import { Link } from 'react-router'
import { usePainel } from '../../api/admin'
import { useSessao } from '../../api/auth'
import { CelulaClassificacao, CelulaFilme } from '../../componentes/CelulaFilme'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { useTitulo } from '../../hooks/useTitulo'
import { fmtData, plural } from '../../utils/formatar'

export default function Painel() {
  useTitulo('Painel')
  const { data: admin } = useSessao()
  const { data: p, isPending, isError, refetch } = usePainel()
  if (isPending) return <Carregando />
  if (isError) return <ErroConsulta aoTentar={() => { void refetch() }} />

  return (
    <>
      <div className="adm-titulo">
        <div><span className="t-label mudo">Painel</span><h1>Olá, {admin?.nome.split(' ')[0]}</h1><p className="mudo">Veja como está o catálogo e escolha o que fazer.</p></div>
        <Link className="btn" to="/admin/filmes/novo">Cadastrar filme</Link>
      </div>
      <ul className="numeros" aria-label="Resumo do catálogo">
        <li style={{ background: '#11242f', color: '#f3f5f4', borderColor: '#11242f', borderRadius: '0 0 0 32px' }}><span className="t-label" style={{ color: '#b4c1c8' }}>Filmes</span><strong>{p.filmes}</strong><span className="t-small" style={{ color: '#b4c1c8' }}>{plural(p.filmesNoMes, 'cadastrado', 'cadastrados')} este mês</span></li>
        <li><span className="t-label mudo">Gêneros</span><strong>{p.generos}</strong><span className="t-small mudo">{p.generosSemFilme ? `${p.generosSemFilme} sem filmes` : 'Todos com filmes'}</span></li>
        <li><span className="t-label mudo">Classificações</span><strong>{p.classificacoes}</strong><span className="t-small mudo">Faixas de idade</span></li>
        <li style={{ background: '#e3a21a', borderColor: '#e3a21a', borderRadius: '0 32px 0 0' }}><span className="t-label" style={{ color: '#3d3010' }}>Administradores</span><strong>{p.administradores}</strong><span className="t-small" style={{ color: '#3d3010' }}>Você está conectado</span></li>
      </ul>

      <section className="pilha" style={{ gap: 14 }} aria-labelledby="t-atalhos">
        <h2 id="t-atalhos" className="t-subheading">Atalhos</h2>
        <div className="grade-atalhos">
          <Link className="atalho-adm" to="/admin/filmes/novo">
            <span aria-hidden="true" style={{ flex: 'none', width: 44, height: 44, background: '#e3a21a', display: 'flex', alignItems: 'center', justifyContent: 'center', font: '500 26px/1 var(--font-mono)' }}>+</span>
            <span className="pilha"><span style={{ fontWeight: 600 }}>Cadastrar filme</span><span className="t-small mudo">Título, capa, sinopse e link</span></span>
          </Link>
          <Link className="atalho-adm" to="/admin/filmes">
            <span aria-hidden="true" style={{ flex: 'none', width: 44, height: 44, borderRadius: '50%', border: '7px solid #11242f' }} />
            <span className="pilha"><span style={{ fontWeight: 600 }}>Lista de filmes</span><span className="t-small mudo">Editar e excluir</span></span>
          </Link>
          <Link className="atalho-adm" to="/admin/generos">
            <span aria-hidden="true" style={{ flex: 'none', width: 0, height: 0, borderLeft: '22px solid transparent', borderRight: '22px solid transparent', borderBottom: '38px solid #2c5566' }} />
            <span className="pilha"><span style={{ fontWeight: 600 }}>Gêneros</span><span className="t-small mudo">Criar, renomear e excluir</span></span>
          </Link>
          <Link className="atalho-adm" to="/admin/classificacoes">
            <span aria-hidden="true" style={{ flex: 'none', width: 44, height: 22, marginTop: 22, borderRadius: '44px 44px 0 0', background: '#c9d6d3' }} />
            <span className="pilha"><span style={{ fontWeight: 600 }}>Classificações</span><span className="t-small mudo">Faixas de idade</span></span>
          </Link>
        </div>
      </section>

      <section className="pilha" style={{ gap: 14 }} aria-labelledby="t-recentes">
        <div className="adm-titulo">
          <h2 id="t-recentes" className="t-subheading">Filmes cadastrados por último</h2>
          <Link to="/admin/filmes" style={{ fontWeight: 600, padding: '10px 0' }}>Ver todos os {p.filmes}</Link>
        </div>
        <div className="caixa-tabela">
          <table className="tabela tabela--cartoes" style={{ minWidth: 640 }}>
            <caption className="sr-only">Filmes cadastrados por último</caption>
            <thead><tr><th scope="col">Filme</th><th scope="col">Gêneros</th><th scope="col">Classificação</th><th scope="col">Cadastrado em</th><th scope="col"><span className="sr-only">Ações</span></th></tr></thead>
            <tbody>
              {p.recentes.map((f) => (
                <tr key={f.id}>
                  <td className="td-filme"><CelulaFilme id={f.id} titulo={f.titulo} imagemUrl={f.imagemUrl} apoio={f.anoLancamento} /></td>
                  <td className="t-small" data-rotulo="Gêneros">{f.generos.map((g) => g.nome).join(', ')}</td>
                  <td data-rotulo="Classificação"><CelulaClassificacao classificacao={f.classificacao} /></td>
                  <td className="t-code mudo" style={{ fontSize: 13, whiteSpace: 'nowrap' }} data-rotulo="Cadastrado em">{fmtData(f.criadoEm)}</td>
                  <td className="td-acoes"><span className="acoes"><Link className="acao" to={`/admin/filmes/${f.id}/editar`}>Editar<span className="sr-only"> {f.titulo}</span></Link></span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="pilha cartao" style={{ gap: 14 }} aria-labelledby="t-sessao">
        <h2 id="t-sessao" className="t-subheading">Sessão</h2>
        <p className="t-small mudo">Esta área só abre para administradores com login. A sessão termina após 30 minutos sem uso.</p>
      </section>
    </>
  )
}
