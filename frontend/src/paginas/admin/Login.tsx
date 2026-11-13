import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router'
import { z } from 'zod'
import { useEntrar, useSessao } from '../../api/auth'
import { ErroApi } from '../../api/cliente'
import { useAvisos } from '../../componentes/avisos-contexto'
import { Campo } from '../../componentes/Campo'
import { Marca } from '../../componentes/Marca'
import { Marcar } from '../../componentes/Marcar'
import { useTitulo } from '../../hooks/useTitulo'

const esquema = z.object({
  email: z.string().trim().min(1, 'Informe o e-mail.').regex(/^[^\s@]+@[^\s@]+\.[^\s@]+$/, 'Digite um e-mail válido, como nome@cineguia.com.'),
  senha: z.string().min(1, 'Informe a senha.'),
})
type Dados = z.infer<typeof esquema>

/** Só volta para dentro do admin (evita redirecionar para outro site por `?volta=`). */
function destinoSeguro(volta: string | null): string {
  return volta && /^\/admin(?:[/?#]|$)/.test(volta) && !volta.startsWith('//') ? volta : '/admin'
}

export default function Login() {
  useTitulo('Entrar')
  const [params] = useSearchParams()
  const navegar = useNavigate()
  const { avisar } = useAvisos()
  const { data: admin } = useSessao()
  const entrar = useEntrar()
  const [mostrar, setMostrar] = useState(false)
  const [falha, setFalha] = useState('')
  const destino = destinoSeguro(params.get('volta'))
  const expirou = params.get('expirou') === '1'
  const saiu = params.get('saiu') === '1'

  const { register, handleSubmit, formState: { errors } } = useForm<Dados>({
    resolver: zodResolver(esquema),
    shouldFocusError: true,
  })

  if (admin && !entrar.isPending && !entrar.isSuccess) return <Navigate to={destino} replace />

  function enviar(d: Dados) {
    setFalha('')
    entrar.mutate({ email: d.email.toLowerCase(), senha: d.senha }, {
      onSuccess: (a) => {
        avisar('positivo', 'Sucesso', `Você entrou como ${a.nome}.`)
        navegar(destino, { replace: true })
      },
      onError: (e) => setFalha(e instanceof ErroApi && e.status === 401
        ? 'E-mail ou senha incorretos. Confira e tente de novo.'
        : e instanceof ErroApi ? e.detail : 'Não foi possível entrar. Tente de novo.'),
    })
  }

  const limparFalha = () => { if (falha) setFalha('') }

  return (
    <div className="login">
      <section className="login__marca escuro" aria-label="CineGuia administração">
        <div aria-hidden="true" style={{ position: 'absolute', right: -140, bottom: -140, width: 480, height: 480, borderRadius: '50%', border: '44px solid #1c3a49' }} />
        <div aria-hidden="true" style={{ position: 'absolute', right: 'clamp(2rem,5vw,4rem)', top: 'clamp(2rem,5vw,4rem)', width: 40, height: 40, background: '#e3a21a' }} />
        <div style={{ position: 'relative' }}><Marca para="/" rotulo="Voltar ao CineGuia" /></div>
        <div className="pilha" style={{ position: 'relative', gap: 16, maxWidth: 460 }}>
          <span className="t-label mudo">Área do administrador</span>
          <p className="t-display-lg" style={{ fontSize: 'clamp(30px,3.6vw,44px)', lineHeight: 1.1 }}>Mantenha o catálogo do seu cineclube em dia.</p>
          <p className="mudo">Cadastre, edite e exclua filmes, gêneros e classificações em um só painel.</p>
        </div>
        <ul className="login__lista t-small mudo" style={{ position: 'relative', margin: 0, padding: 0, listStyle: 'none', display: 'flex', flexDirection: 'column', gap: 10, maxWidth: 420 }}>
          <li><span className="ponto-verde" aria-hidden="true" />Conexão protegida por HTTPS.</li>
          <li><span className="ponto-verde" aria-hidden="true" />Sua senha é guardada como hash, nunca em texto puro.</li>
          <li><span className="ponto-verde" aria-hidden="true" style={{ background: '#e3a21a', borderRadius: 0 }} />A sessão termina sozinha após 30 minutos sem atividade.</li>
        </ul>
      </section>
      <main className="login__form" id="conteudo" tabIndex={-1}>
        <div className="login__caixa">
          {expirou && <div className="aviso" role="status"><span className="aviso__status">Aviso</span><span>Sua sessão expirou por inatividade. Entre de novo para continuar.</span></div>}
          {saiu && <div className="aviso aviso--positivo" role="status"><span className="aviso__status">Sucesso</span><span>Você saiu. A sessão foi encerrada.</span></div>}
          <div className="pilha" style={{ gap: 8 }}>
            <h1 className="t-heading" style={{ fontSize: 32, lineHeight: 1.15 }}>Entrar</h1>
            <p className="mudo">Use o e-mail e a senha cadastrados para a sua equipe.</p>
          </div>
          <form noValidate className="pilha" style={{ gap: 18, padding: 28, background: '#fff', border: '1px solid var(--line)', borderRadius: '0 0 48px 0' }}
            onSubmit={(e) => { void handleSubmit(enviar)(e) }}>
            <Campo id="l-email" rotulo="E-mail" type="email" inputMode="email" autoComplete="username" spellCheck={false} autoCapitalize="none" placeholder="nome@cineguia.com"
              erro={errors.email?.message} {...register('email', { onChange: limparFalha })} />
            <div className="pilha" style={{ gap: 6 }}>
              <Campo id="l-senha" rotulo="Senha" type={mostrar ? 'text' : 'password'} autoComplete="current-password"
                erro={errors.senha?.message} {...register('senha', { onChange: limparFalha })} />
              <Marcar classe="t-small" checked={mostrar} onChange={(e) => setMostrar(e.target.checked)}>Mostrar senha</Marcar>
            </div>
            <div>{falha && <div className="aviso aviso--negativo" role="alert"><span className="aviso__status">Erro</span><span>{falha}</span></div>}</div>
            <button className="btn btn--lg btn--bloco" type="submit" disabled={entrar.isPending}>{entrar.isPending ? 'Entrando…' : 'Entrar'}</button>
          </form>
          {import.meta.env.DEV && (
            <div className="caixa-ambar">
              <span className="t-label" style={{ color: '#52616b' }}>Para testar</span>
              <span>E-mail <span className="t-code">maria@cineguia.com</span> e a senha definida em <span className="t-code">ADMIN_SENHA</span> no seu <span className="t-code">.env</span>.</span>
            </div>
          )}
          <Link to="/" style={{ alignSelf: 'flex-start', fontWeight: 600, padding: '10px 0' }}>Voltar ao catálogo</Link>
        </div>
      </main>
    </div>
  )
}
