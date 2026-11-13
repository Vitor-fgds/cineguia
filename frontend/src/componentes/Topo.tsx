import { useState } from 'react'
import { Link, NavLink } from 'react-router'
import { useSessao } from '../api/auth'
import { Marca } from './Marca'

const ITENS = [
  { para: '/', rotulo: 'Início', exato: true },
  { para: '/filmes', rotulo: 'Catálogo' },
  { para: '/generos', rotulo: 'Gêneros' },
  { para: '/sobre', rotulo: 'Sobre' },
]

export function Topo() {
  const [aberto, setAberto] = useState(false)
  const { data: admin } = useSessao()
  return (
    <header className="topo escuro">
      <div className="container topo__linha">
        <Marca />
        <button type="button" className="menu-btn" aria-expanded={aberto} aria-controls="menu-principal" onClick={() => setAberto((a) => !a)}>
          <span className="menu-btn__barras" aria-hidden="true"><span /><span /><span /></span>
          Menu
        </button>
        <nav id="menu-principal" className={aberto ? 'nav aberto' : 'nav'} aria-label="Menu principal"
          onClick={(e) => { if ((e.target as HTMLElement).closest('a')) setAberto(false) }}>
          {ITENS.map((i) => <NavLink key={i.para} to={i.para} end={i.exato}>{i.rotulo}</NavLink>)}
          <Link className="btn btn--contorno btn--sm" to="/admin">{admin ? 'Painel do administrador' : 'Área do administrador'}</Link>
        </nav>
      </div>
    </header>
  )
}
