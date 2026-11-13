import { Link } from 'react-router'

export function Marca({ para = '/', rotulo = 'CineGuia, página inicial' }: { para?: string, rotulo?: string }) {
  return (
    <Link className="marca" to={para} aria-label={rotulo}>
      <span className="marca__simbolo" aria-hidden="true" />
      <span className="marca__nome">CineGuia</span>
    </Link>
  )
}
