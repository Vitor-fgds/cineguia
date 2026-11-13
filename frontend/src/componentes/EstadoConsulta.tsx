import { Vazio } from './Vazio'

export function Carregando({ texto = 'Carregando…' }: { texto?: string }) {
  return <p className="mudo" role="status" style={{ padding: '2rem 0' }}>{texto}</p>
}

/** Falha de rede/servidor: mensagem + "Tentar de novo". */
export function ErroConsulta({ aoTentar }: { aoTentar: () => void }) {
  return (
    <Vazio>
      <h2 className="t-heading">Não foi possível carregar.</h2>
      <p className="mudo">Verifique a internet e tente de novo.</p>
      <div><button type="button" className="btn" onClick={aoTentar}>Tentar de novo</button></div>
    </Vazio>
  )
}
