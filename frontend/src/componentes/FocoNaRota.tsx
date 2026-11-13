import { useEffect, useRef } from 'react'
import { useLocation } from 'react-router'

/** A cada troca de rota (não na 1ª carga): volta ao topo e leva o foco ao `<main id="conteudo">`. */
export function FocoNaRota() {
  const { pathname } = useLocation()
  const anterior = useRef(pathname)
  useEffect(() => {
    if (anterior.current === pathname) return // 1ª carga (e o efeito duplo do StrictMode)
    anterior.current = pathname
    window.scrollTo(0, 0)
    // O <main> de telas carregadas sob demanda (lazy) pode aparecer alguns quadros depois.
    let tentativas = 0
    let quadro = 0
    const focar = () => {
      const main = document.getElementById('conteudo')
      if (main) main.focus({ preventScroll: true })
      else if (tentativas++ < 30) quadro = requestAnimationFrame(focar)
    }
    focar()
    return () => cancelAnimationFrame(quadro)
  }, [pathname])
  return null
}
