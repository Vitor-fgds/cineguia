import { useTitulo } from '../hooks/useTitulo'

/** Tela ainda não construída (fases 9 e 10): só o título. */
export function PaginaProvisoria({ titulo, aba }: { titulo: string, aba?: string }) {
  useTitulo(aba ?? titulo)
  return (
    <section className="container secao" style={{ paddingBottom: 'clamp(3.5rem,7vw,6rem)' }}>
      <h1 className="t-display-lg">{titulo}</h1>
    </section>
  )
}
