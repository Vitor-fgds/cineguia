import { Link } from 'react-router'
import type { FilmeResumo } from '../api/tipos'
import { Capa } from './Capa'
import { Nota } from './Nota'
import { Selo } from './Selo'

export function CardFilme({ filme }: { filme: FilmeResumo }) {
  const generos = filme.generos.map((g) => g.nome).join(', ')
  return (
    <li>
      <Link className="card-filme" to={`/filmes/${filme.id}`}>
        <Capa id={filme.id} titulo={filme.titulo} imagemUrl={filme.imagemUrl} />
        <span className="card-filme__corpo">
          <span className="card-filme__topo">
            <span className="card-filme__titulo">{filme.titulo}</span>
            <Selo classificacao={filme.classificacao} />
          </span>
          <span className="card-filme__meta">{filme.anoLancamento} · {generos}</span>
          <Nota valor={filme.nota} />
        </span>
      </Link>
    </li>
  )
}
