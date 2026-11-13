import { Link } from 'react-router'
import { Vazio } from '../../componentes/Vazio'
import { useTitulo } from '../../hooks/useTitulo'

export default function NaoEncontrada({ mensagem }: { mensagem?: string }) {
  useTitulo('Página não encontrada')
  return (
    <section className="container" style={{ paddingBlock: 'clamp(4rem,8vw,7.5rem)' }}>
      <Vazio>
        <span className="t-label mudo">Erro 404</span>
        <h1 className="t-heading">Página não encontrada.</h1>
        <p className="mudo">{mensagem ?? 'O endereço digitado não existe no CineGuia.'}</p>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
          <Link className="btn" to="/filmes">Ir para o catálogo</Link>
          <Link className="btn btn--contorno" to="/">Página inicial</Link>
        </div>
      </Vazio>
    </section>
  )
}
