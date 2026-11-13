import type { InputHTMLAttributes, ReactNode, Ref } from 'react'

type Props = Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> & { children: ReactNode, ref?: Ref<HTMLInputElement>, classe?: string }

/** Caixa de marcar do protótipo (`.marcar`). */
export function Marcar({ children, classe, ...resto }: Props) {
  return (
    <label className={classe ? `marcar ${classe}` : 'marcar'}>
      <input type="checkbox" {...resto} />
      {children}
    </label>
  )
}
