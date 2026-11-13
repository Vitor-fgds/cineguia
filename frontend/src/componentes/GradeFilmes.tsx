import type { FilmeResumo } from '../api/tipos'
import { CardFilme } from './CardFilme'

export function GradeFilmes({ filmes }: { filmes: FilmeResumo[] }) {
  return (
    <ul className="grade-filmes">
      {filmes.map((f) => <CardFilme key={f.id} filme={f} />)}
    </ul>
  )
}
