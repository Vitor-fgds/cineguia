import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { AvisosContexto, type TipoAviso } from './avisos-contexto'

interface Item { id: number, tipo: TipoAviso, status: string, texto: string }

const DURACAO_MS = 6000
let proximoId = 1

function ItemAviso({ item, fechar }: { item: Item, fechar: (id: number) => void }) {
  useEffect(() => {
    const t = setTimeout(() => fechar(item.id), DURACAO_MS)
    return () => clearTimeout(t)
  }, [item.id, fechar])

  const classe = item.tipo === 'neutro' ? 'aviso' : `aviso aviso--${item.tipo}`
  return (
    <div className={classe} role={item.tipo === 'negativo' ? 'alert' : 'status'}>
      <span className="aviso__status">{item.status}</span>
      <span>{item.texto}</span>
      <button type="button" onClick={() => fechar(item.id)}>Fechar</button>
    </div>
  )
}

/** Provedor dos avisos (toasts) e a região `aria-live` onde eles aparecem. */
export function Avisos({ children }: { children: ReactNode }) {
  const [itens, setItens] = useState<Item[]>([])
  const fechar = useCallback((id: number) => setItens((l) => l.filter((i) => i.id !== id)), [])
  const avisar = useCallback(
    (tipo: TipoAviso, status: string, texto: string) =>
      setItens((l) => [...l, { id: proximoId++, tipo, status, texto }]),
    [],
  )
  const valor = useMemo(() => ({ avisar }), [avisar])

  return (
    <AvisosContexto value={valor}>
      {children}
      <div id="avisos" aria-live="polite" aria-atomic="false">
        {itens.map((i) => <ItemAviso key={i.id} item={i} fechar={fechar} />)}
      </div>
    </AvisosContexto>
  )
}
