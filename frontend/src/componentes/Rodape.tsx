import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router'
import { api } from '../api/cliente'
import type { Genero } from '../api/tipos'
import { Marca } from './Marca'

export function Rodape() {
  const { data } = useQuery({ queryKey: ['generos'], queryFn: () => api.get<Genero[]>('/api/generos'), staleTime: 60_000 })
  const populares = (data ?? []).filter((g) => g.qtdFilmes > 0).sort((a, b) => b.qtdFilmes - a.qtdFilmes).slice(0, 5)
  return (
    <footer className="rodape escuro">
      <div className="container">
        <div className="rodape__grade">
          <div className="pilha" style={{ gap: 14 }}>
            <Marca />
            <span className="mudo">Ache o filme certo em poucos cliques.</span>
          </div>
          <nav className="pilha" style={{ gap: 6 }} aria-label="Rodapé">
            <span className="t-label mudo" style={{ marginBottom: 6 }}>Navegação</span>
            <Link to="/">Início</Link>
            <Link to="/filmes">Catálogo</Link>
            <Link to="/generos">Gêneros</Link>
            <Link to="/sobre">Sobre o projeto</Link>
            <Link to="/admin">Área do administrador</Link>
          </nav>
          <nav className="pilha" style={{ gap: 6 }} aria-label="Gêneros populares">
            <span className="t-label mudo" style={{ marginBottom: 6 }}>Gêneros populares</span>
            {populares.map((g) => <Link key={g.id} to={`/generos/${g.id}`}>{g.nome}</Link>)}
          </nav>
          <div className="pilha" style={{ gap: 12 }}>
            <span className="t-label mudo">Um sistema</span>
            <img src="/djvi-logo-reversa.svg" width="72" height="56" alt="DJVI Sistemas Web" />
            <span className="t-small mudo">Sistemas web simples, seguros e feitos para o seu negócio.</span>
          </div>
        </div>
        <div className="rodape__base">
          <span>© 2026 CineGuia · DJVI Sistemas Web</span>
          <span><span className="ponto-verde" aria-hidden="true" />Conexão segura (HTTPS)</span>
        </div>
      </div>
    </footer>
  )
}
