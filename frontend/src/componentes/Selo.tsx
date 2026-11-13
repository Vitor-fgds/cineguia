import type { Referencia } from '../api/tipos'
import { corClassif } from '../utils/capas'

/** Selo da classificação indicativa, com texto para leitor de tela. */
export function Selo({ classificacao, tamanho }: { classificacao?: Pick<Referencia, 'nome'> | null, tamanho?: 'p' | 'g' }) {
  const k = corClassif(classificacao)
  const nome = classificacao ? classificacao.nome : 'não informada'
  return (
    <span className={tamanho ? `selo selo--${tamanho}` : 'selo'} style={{ background: k.bg, color: k.fg }} title={`Classificação: ${nome}`}>
      <span aria-hidden="true">{k.rot}</span>
      <span className="sr-only">Classificação: {nome}</span>
    </span>
  )
}
