import { Fragment } from 'react'
import { Link } from 'react-router'

export interface ItemMigalha { texto: string, para?: string }

/** Último item = página atual (`aria-current`). Itens sem `para` e não-últimos viram texto simples. */
export function Migalhas({ itens }: { itens: ItemMigalha[] }) {
  return (
    <nav className="migalhas" aria-label="Você está em">
      {itens.map((item, i) => {
        const ultimo = i === itens.length - 1
        return (
          <Fragment key={i}>
            {i > 0 && <span aria-hidden="true">/</span>}
            {ultimo ? <span aria-current="page">{item.texto}</span>
              : item.para ? <Link to={item.para}>{item.texto}</Link> : <span>{item.texto}</span>}
          </Fragment>
        )
      })}
    </nav>
  )
}
