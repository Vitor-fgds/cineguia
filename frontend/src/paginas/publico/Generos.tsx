import { Navigate } from 'react-router'
import { useGeneros } from '../../api/generos'
import { Carregando, ErroConsulta } from '../../componentes/EstadoConsulta'
import { useTitulo } from '../../hooks/useTitulo'

/** `/generos` não tem tela própria: leva ao gênero Drama (ou ao primeiro com filmes), como no protótipo. */
export default function Generos() {
  useTitulo('Gêneros')
  const { data, isError, refetch } = useGeneros()
  if (isError) return <div className="container secao"><ErroConsulta aoTentar={() => { void refetch() }} /></div>
  if (!data) return <div className="container"><Carregando /></div>
  const escolhido = data.find((g) => g.nome === 'Drama' && g.qtdFilmes > 0) ?? data.find((g) => g.qtdFilmes > 0) ?? data[0]
  return escolhido ? <Navigate to={`/generos/${escolhido.id}`} replace /> : <Navigate to="/filmes" replace />
}
