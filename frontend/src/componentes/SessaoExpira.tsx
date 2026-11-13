import { useQueryClient } from '@tanstack/react-query'
import { useEffect, useRef } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { definirAoExpirar } from '../api/cliente'
import { CHAVE_SESSAO } from '../api/auth'

/** 401 numa tela do admin = sessão expirada (RN09): limpa a sessão e leva ao login com aviso. */
export function SessaoExpira() {
  const qc = useQueryClient()
  const navegar = useNavigate()
  const local = useLocation()
  const atual = useRef(local)
  useEffect(() => { atual.current = local })

  useEffect(() => {
    definirAoExpirar(() => {
      const { pathname, search } = atual.current
      if (!pathname.startsWith('/admin') || pathname === '/admin/login') return
      qc.setQueryData(CHAVE_SESSAO, null)
      navegar(`/admin/login?expirou=1&volta=${encodeURIComponent(pathname + search)}`, { replace: true })
    })
    return () => definirAoExpirar(null)
  }, [qc, navegar])
  return null
}
