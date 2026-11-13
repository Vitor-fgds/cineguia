import type { ReactNode, Ref, SelectHTMLAttributes } from 'react'

type Props = SelectHTMLAttributes<HTMLSelectElement> & {
  id: string
  rotulo: ReactNode
  erro?: string
  ref?: Ref<HTMLSelectElement>
}

/** Lista de seleção com a seta do protótipo. Passe as `<option>` como filhos. */
export function Selecao({ id, rotulo, erro, children, ...resto }: Props) {
  return (
    <div className="campo">
      <label className="campo__rotulo" htmlFor={id}>{rotulo}</label>
      <div className="selecao">
        <select className="controle" id={id} aria-invalid={erro ? true : undefined} aria-describedby={erro ? `${id}-erro` : undefined} {...resto}>
          {children}
        </select>
      </div>
      {erro && <span className="campo__erro" id={`${id}-erro`}>{erro}</span>}
    </div>
  )
}
