import { useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router'
import { prefetchFilme } from '../api/filmes'
import type { FilmeResumo } from '../api/tipos'
import { Capa } from './Capa'
import { Nota } from './Nota'
import { Selo } from './Selo'

export function CardFilme({ filme }: { filme: FilmeResumo }) {
  const qc = useQueryClient()
  const prefetch = () => { void prefetchFilme(qc, filme.id) }
  const generos = filme.generos.map((g) => g.nome).join(', ')
  return (
    <li>
      <Link className="card-filme" to={`/filmes/${filme.id}`} onMouseEnter={prefetch} onFocus={prefetch}>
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
