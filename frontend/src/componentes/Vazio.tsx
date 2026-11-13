import type { ReactNode } from 'react'

/** Estado vazio / erro de página: forma geométrica + o conteúdo (título, texto, ações). */
export function Vazio({ children }: { children: ReactNode }) {
  return (
    <div className="vazio">
      <span className="vazio__forma" aria-hidden="true" />
      {children}
    </div>
  )
}
