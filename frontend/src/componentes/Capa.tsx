import { useState } from 'react'
import { composicaoDaCapa, PAL, urlSegura } from '../utils/capas'

interface Props {
  id?: number
  titulo?: string
  imagemUrl?: string | null
  mini?: boolean
  /** Capa que é o maior elemento da tela (detalhe): carrega já e com prioridade, sem `lazy`. */
  prioritaria?: boolean
}

/** Capa geométrica do protótipo; a imagem real fica por cima e some se falhar. */
export function Capa({ id, titulo, imagemUrl, mini, prioritaria }: Props) {
  const [falhou, setFalhou] = useState<string | null>(null)
  const q = composicaoDaCapa(id)
  const url = urlSegura(imagemUrl)
  return (
    <span className={mini ? 'poster poster--mini' : 'poster'} style={{ background: PAL[q[0]] }} aria-hidden="true">
      <span className="poster__c" style={{ left: q[4], top: q[5], width: q[6], borderRadius: q[7], background: PAL[q[1]] }} />
      <span className="poster__q" style={{ left: q[8], top: q[9], background: PAL[q[2]] }} />
      <span className="poster__t" style={{ background: PAL[q[0]], color: PAL[q[3]] }}>{titulo || 'Título do filme'}</span>
      {url && falhou !== url && (
        <img src={url} alt="" loading={prioritaria ? 'eager' : 'lazy'} fetchPriority={prioritaria ? 'high' : undefined} decoding="async" onError={() => setFalhou(url)} />
      )}
    </span>
  )
}
