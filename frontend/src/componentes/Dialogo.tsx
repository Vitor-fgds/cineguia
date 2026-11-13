import { useEffect, useId, useRef, type ReactNode } from 'react'
import { createPortal } from 'react-dom'
import { Link } from 'react-router'

/** Com `para`, o botão é um link interno (ex.: "Ver os filmes") e também fecha o diálogo. */
export interface BotaoDialogo<V> { rotulo: string, classe?: string, valor: V, para?: string }

interface Props<V> {
  titulo: string
  texto: ReactNode
  botoes: BotaoDialogo<V>[]
  /** Recebe o `valor` do botão, ou `null` ao fechar com Esc ou clicando fora. */
  aoEscolher: (valor: V | null) => void
}

const FOCAVEIS = 'button:not([disabled]), a[href], input, select, textarea, [tabindex]:not([tabindex="-1"])'

/** Diálogo modal (RN07): foco preso, Esc fecha, o foco volta ao elemento que abriu. */
export function Dialogo<V>({ titulo, texto, botoes, aoEscolher }: Props<V>) {
  const id = useId()
  const caixa = useRef<HTMLDivElement>(null)
  const escolher = useRef(aoEscolher)
  useEffect(() => { escolher.current = aoEscolher })

  useEffect(() => {
    const anterior = document.activeElement as HTMLElement | null
    caixa.current?.querySelector<HTMLElement>('button, a[href]')?.focus()

    const tecla = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault()
        escolher.current(null)
      } else if (e.key === 'Tab' && caixa.current) {
        const itens = Array.from(caixa.current.querySelectorAll<HTMLElement>(FOCAVEIS))
        const primeiro = itens[0]
        const ultimo = itens[itens.length - 1]
        if (!primeiro || !ultimo) return
        if (e.shiftKey && document.activeElement === primeiro) { e.preventDefault(); ultimo.focus() }
        else if (!e.shiftKey && document.activeElement === ultimo) { e.preventDefault(); primeiro.focus() }
      }
    }
    document.addEventListener('keydown', tecla)
    return () => {
      document.removeEventListener('keydown', tecla)
      if (anterior && document.contains(anterior)) anterior.focus()
    }
  }, [])

  return createPortal(
    <div className="fundo-dialogo" onClick={(e) => { if (e.target === e.currentTarget) aoEscolher(null) }}>
      <div className="dialogo" role="dialog" aria-modal="true" aria-labelledby={`${id}-t`} aria-describedby={`${id}-d`} ref={caixa}>
        <h2 id={`${id}-t`}>{titulo}</h2>
        <p id={`${id}-d`}>{texto}</p>
        <div className="dialogo__acoes">
          {botoes.map((b) => {
            const classe = `btn ${b.classe ?? ''}`.trim()
            return b.para
              ? <Link key={b.rotulo} to={b.para} className={classe} onClick={() => aoEscolher(b.valor)}>{b.rotulo}</Link>
              : <button key={b.rotulo} type="button" className={classe} onClick={() => aoEscolher(b.valor)}>{b.rotulo}</button>
          })}
        </div>
      </div>
    </div>,
    document.body,
  )
}
