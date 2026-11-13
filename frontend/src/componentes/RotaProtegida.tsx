import { Navigate, Outlet, useLocation } from 'react-router'
import { useSessao } from '../api/auth'

/** Só deixa passar quem tem sessão; senão vai ao login e volta depois (`volta`). */
export function RotaProtegida() {
  const { data: admin, isPending } = useSessao()
  const { pathname, search } = useLocation()
  if (isPending) return <p className="container secao mudo" role="status">Verificando a sessão…</p>
  if (!admin) return <Navigate to={`/admin/login?volta=${encodeURIComponent(pathname + search)}`} replace />
  return <Outlet />
}
