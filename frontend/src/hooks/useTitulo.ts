import { useEffect } from 'react'

const TITULO_PADRAO = 'CineGuia | Ache o filme certo em poucos cliques'

/** Define `document.title` como "<tela> | CineGuia" (ou o título padrão sem tela). */
export function useTitulo(tela?: string): void {
  useEffect(() => {
    document.title = tela ? `${tela} | CineGuia` : TITULO_PADRAO
  }, [tela])
}
