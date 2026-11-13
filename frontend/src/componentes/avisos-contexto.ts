import { createContext, useContext } from 'react'

export type TipoAviso = 'positivo' | 'negativo' | 'neutro'

export interface Avisador {
  /** Mostra um aviso por 6 s. Ex.: avisar('positivo', 'Sucesso', 'Filme salvo.') */
  avisar: (tipo: TipoAviso, status: string, texto: string) => void
}

export const AvisosContexto = createContext<Avisador | null>(null)

export function useAvisos(): Avisador {
  const ctx = useContext(AvisosContexto)
  if (!ctx) throw new Error('useAvisos precisa estar dentro de <Avisos>.')
  return ctx
}
