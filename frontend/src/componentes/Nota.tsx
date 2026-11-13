import { fmtNota } from '../utils/formatar'

export function Nota({ valor }: { valor: number | null | undefined }) {
  if (valor == null) return <span className="nota"><span className="mudo">Sem nota</span></span>
  return (
    <span className="nota">
      <span className="nota__barra" aria-hidden="true"><span style={{ width: `${Number(valor) * 10}%` }} /></span>
      Nota {fmtNota(valor)}
    </span>
  )
}
