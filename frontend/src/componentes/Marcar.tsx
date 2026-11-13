import type { InputHTMLAttributes, ReactNode, Ref } from 'react'

type Props = Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> & { children: ReactNode, ref?: Ref<HTMLInputElement> }

/** Caixa de marcar do protótipo (`.marcar`). */
export function Marcar({ children, ...resto }: Props) {
  return (
    <label className="marcar">
      <input type="checkbox" {...resto} />
      {children}
    </label>
  )
}
