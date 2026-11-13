import { Link, Outlet, useLocation, useNavigate } from 'react-router'
import { useSair, useSessao } from '../api/auth'
import { Marca } from './Marca'

function ItemMenu({ para, ativo, classe, children }: { para: string, ativo: boolean, classe?: string, children: string }) {
  return <Link to={para} className={classe} aria-current={ativo ? 'page' : undefined}>{children}</Link>
}

export function LayoutAdmin() {
  const { pathname } = useLocation()
  const navegar = useNavigate()
  const { data: admin } = useSessao()
  const sair = useSair()

  const novo = pathname === '/admin/filmes/novo'
  const filmes = pathname.startsWith('/admin/filmes') && !novo

  return (
    <>
      <header className="adm-topo escuro">
        <div className="adm-topo__linha">
          <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
            <Marca para="/admin" rotulo="CineGuia, painel" />
            <span className="etiqueta">Administração</span>
          </div>
          <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: '12px 20px' }}>
            <span className="t-small mudo sessao-info"><span className="ponto-verde" aria-hidden="true" />Sessão ativa · expira após 30 min sem uso</span>
            {admin && (
              <span className="usuario">
                <span className="avatar" aria-hidden="true">{admin.nome.charAt(0)}</span>
                <span className="pilha"><span style={{ fontWeight: 600 }}>{admin.nome}</span><span className="mudo">{admin.email}</span></span>
              </span>
            )}
            <button type="button" className="btn btn--contorno btn--sm" disabled={sair.isPending}
              onClick={() => sair.mutate(undefined, { onSuccess: () => navegar('/admin/login?saiu=1', { replace: true }) })}>Sair</button>
          </div>
        </div>
      </header>
      <div className="adm-corpo">
        <nav className="adm-menu" aria-label="Administração">
          <ItemMenu para="/admin" ativo={pathname === '/admin'}>Painel</ItemMenu>
          <ItemMenu para="/admin/filmes" ativo={filmes}>Filmes</ItemMenu>
          <ItemMenu para="/admin/generos" ativo={pathname === '/admin/generos'}>Gêneros</ItemMenu>
          <ItemMenu para="/admin/classificacoes" ativo={pathname === '/admin/classificacoes'}>Classificações</ItemMenu>
          <hr />
          <ItemMenu para="/admin/filmes/novo" ativo={novo} classe="adm-menu__novo">Cadastrar filme</ItemMenu>
          <ItemMenu para="/" ativo={false} classe="adm-menu__site">Ver o site público</ItemMenu>
        </nav>
        <main className="adm-conteudo" id="conteudo" tabIndex={-1}><Outlet /></main>
      </div>
    </>
  )
}
