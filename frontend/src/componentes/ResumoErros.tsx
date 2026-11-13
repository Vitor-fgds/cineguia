import { useEffect, useRef } from 'react'
import { plural } from '../utils/formatar'

export interface ErroCampo { id: string, mensagem: string }

/** Caixa no topo do formulário; cada erro é um link que leva o foco ao campo. Ganha o foco ao aparecer. */
export function ResumoErros({ erros }: { erros: ErroCampo[] }) {
  const ref = useRef<HTMLDivElement>(null)
  const vazio = erros.length === 0
  useEffect(() => {
    if (!vazio) ref.current?.focus()
  }, [vazio])
  if (vazio) return null

  return (
    <div className="resumo-erros" role="alert" tabIndex={-1} ref={ref}>
      <strong>Erro: corrija {plural(erros.length, 'campo', 'campos')} antes de salvar.</strong>
      <ul>
        {erros.map((e) => (
          <li key={e.id}>
            <a href={`#${e.id}`} onClick={(ev) => {
              ev.preventDefault()
              const alvo = document.getElementById(e.id)
              alvo?.scrollIntoView({ block: 'center' })
              alvo?.focus()
            }}>{e.mensagem}</a>
          </li>
        ))}
      </ul>
    </div>
  )
}
