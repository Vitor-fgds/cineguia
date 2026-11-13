import type { ReactNode } from 'react'
import type { Referencia } from '../api/tipos'
import { Capa } from './Capa'
import { Selo } from './Selo'

/** Miniatura + título + linha de apoio, como nas tabelas do administrador (`.filme-celula`). */
export function CelulaFilme({ id, titulo, imagemUrl, apoio }: { id: number, titulo: string, imagemUrl: string | null, apoio: ReactNode }) {
  return (
    <span className="filme-celula">
      <Capa id={id} titulo={titulo} imagemUrl={imagemUrl} mini />
      <span className="pilha"><span style={{ fontWeight: 600 }}>{titulo}</span><span className="t-small mudo">{apoio}</span></span>
    </span>
  )
}

/** Selo pequeno + nome da classificação (o selo já tem texto para leitor de tela). */
export function CelulaClassificacao({ classificacao, nowrap }: { classificacao: Referencia, nowrap?: boolean }) {
  return (
    <span className="t-small" style={{ display: 'inline-flex', alignItems: 'center', gap: 8, whiteSpace: nowrap ? 'nowrap' : undefined }}>
      <Selo classificacao={classificacao} tamanho="p" /><span aria-hidden="true">{classificacao.nome}</span>
    </span>
  )
}
