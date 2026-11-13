import { useTitulo } from '../../hooks/useTitulo'

export default function Login() {
  useTitulo('Entrar')
  return (
    <div className="login">
      <main className="login__form" id="conteudo" tabIndex={-1}>
        <div className="login__caixa">
          <h1 className="t-heading">Entrar</h1>
        </div>
      </main>
    </div>
  )
}
