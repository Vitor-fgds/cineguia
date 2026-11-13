interface Props {
  /** Página atual, a partir de 1. */
  pagina: number
  totalPaginas: number
  totalItens: number
  tamanho: number
  aoMudar: (pagina: number) => void
  rotulo?: string
}

export function Paginacao({ pagina, totalPaginas, totalItens, tamanho, aoMudar, rotulo = 'Páginas do catálogo' }: Props) {
  const ini = (pagina - 1) * tamanho
  const fim = Math.min(ini + tamanho, totalItens)
  return (
    <nav className="paginacao" aria-label={rotulo}>
      <span className="t-small mudo">Mostrando {ini + 1} a {fim} de {totalItens} · página {pagina} de {totalPaginas}</span>
      <div className="paginacao__botoes">
        <button type="button" className="btn btn--contorno btn--sm" disabled={pagina <= 1} onClick={() => aoMudar(pagina - 1)}>Anterior</button>
        {Array.from({ length: totalPaginas }, (_, i) => i + 1).map((n) =>
          n === pagina
            ? <button key={n} type="button" className="pag" aria-current="page" aria-label={`Página ${n}, atual`}>{n}</button>
            : <button key={n} type="button" className="pag" aria-label={`Ir para a página ${n}`} onClick={() => aoMudar(n)}>{n}</button>,
        )}
        <button type="button" className="btn btn--contorno btn--sm" disabled={pagina >= totalPaginas} onClick={() => aoMudar(pagina + 1)}>Próxima</button>
      </div>
    </nav>
  )
}
