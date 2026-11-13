import type { InputHTMLAttributes, ReactNode, Ref, TextareaHTMLAttributes } from 'react'

interface Base {
  id: string
  rotulo: ReactNode
  dica?: ReactNode
  erro?: string
}

function ids(id: string, dica: ReactNode, erro?: string) {
  const lista = [dica ? `${id}-dica` : '', erro ? `${id}-erro` : ''].filter(Boolean).join(' ')
  return lista || undefined
}

function Rodape({ id, dica, erro }: Pick<Base, 'id' | 'dica' | 'erro'>) {
  return (
    <>
      {dica && <span className="campo__dica" id={`${id}-dica`}>{dica}</span>}
      {erro && <span className="campo__erro" id={`${id}-erro`}>{erro}</span>}
    </>
  )
}

type PropsInput = Base & InputHTMLAttributes<HTMLInputElement> & { ref?: Ref<HTMLInputElement> }

/** Campo de texto com rótulo, dica e erro (`aria-invalid` + `aria-describedby`). Aceita `ref` do react-hook-form. */
export function Campo({ id, rotulo, dica, erro, ...resto }: PropsInput) {
  return (
    <div className="campo">
      <label className="campo__rotulo" htmlFor={id}>{rotulo}</label>
      <input className="controle" id={id} aria-invalid={erro ? true : undefined} aria-describedby={ids(id, dica, erro)} {...resto} />
      <Rodape id={id} dica={dica} erro={erro} />
    </div>
  )
}

type PropsTexto = Base & TextareaHTMLAttributes<HTMLTextAreaElement> & { ref?: Ref<HTMLTextAreaElement> }

export function CampoTexto({ id, rotulo, dica, erro, ...resto }: PropsTexto) {
  return (
    <div className="campo">
      <label className="campo__rotulo" htmlFor={id}>{rotulo}</label>
      <textarea className="controle" id={id} aria-invalid={erro ? true : undefined} aria-describedby={ids(id, dica, erro)} {...resto} />
      <Rodape id={id} dica={dica} erro={erro} />
    </div>
  )
}
