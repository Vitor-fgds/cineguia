import { useLocation } from 'react-router'

/** Mostra a rota atual (caminho + query), para conferir o que vai para a URL. */
export function Sonda() {
  const { pathname, search } = useLocation()
  return <output data-testid="rota">{pathname + search}</output>
}
