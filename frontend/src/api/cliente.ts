import type { ProblemDetail } from './tipos'

/** Erro devolvido pela API já convertido do ProblemDetail. */
export class ErroApi extends Error {
  readonly status: number
  readonly title: string
  readonly detail: string
  readonly errors: Record<string, string>
  /** Filmes vinculados, no 409 de exclusão de gênero/classificação em uso. */
  readonly qtdFilmes: number | undefined

  constructor(status: number, p: ProblemDetail = {}) {
    const detail = p.detail ?? 'Não foi possível concluir a operação. Tente de novo.'
    super(detail)
    this.name = 'ErroApi'
    this.status = status
    this.title = p.title ?? 'Erro'
    this.detail = detail
    this.errors = p.errors ?? {}
    this.qtdFilmes = p.qtdFilmes
  }
}

type Metodo = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

let aoExpirar: (() => void) | null = null

/** Registra o que fazer quando uma rota protegida responde 401 (sessão expirada). */
export function definirAoExpirar(fn: (() => void) | null): void {
  aoExpirar = fn
}

function lerCookie(nome: string): string | undefined {
  const par = document.cookie.split('; ').find((c) => c.startsWith(nome + '='))
  return par ? decodeURIComponent(par.slice(nome.length + 1)) : undefined
}

async function lerProblema(res: Response): Promise<ProblemDetail> {
  try {
    return (await res.json()) as ProblemDetail
  } catch {
    return {}
  }
}

async function requisitar<T>(metodo: Metodo, caminho: string, corpo?: unknown, repetiu = false): Promise<T> {
  const cabecalhos: Record<string, string> = { Accept: 'application/json' }
  if (corpo !== undefined && !(corpo instanceof FormData)) cabecalhos['Content-Type'] = 'application/json'
  if (metodo !== 'GET') {
    const xsrf = lerCookie('XSRF-TOKEN')
    if (xsrf) cabecalhos['X-XSRF-TOKEN'] = xsrf
  }

  let res: Response
  try {
    res = await fetch(caminho, {
      method: metodo,
      credentials: 'same-origin',
      headers: cabecalhos,
      body: corpo === undefined ? undefined : corpo instanceof FormData ? corpo : JSON.stringify(corpo),
    })
  } catch {
    throw new ErroApi(0, { title: 'Sem conexão', detail: 'Sem conexão com o servidor. Verifique a internet e tente de novo.' })
  }

  if (res.ok) {
    return (res.status === 204 ? undefined : await res.json()) as T
  }

  const problema = await lerProblema(res)

  // O Spring apaga o cookie CSRF no login/logout e o recria nesta resposta: repete uma vez.
  if (res.status === 403 && problema.title === 'Token CSRF inválido' && !repetiu) {
    return requisitar<T>(metodo, caminho, corpo, true)
  }
  if (res.status === 401 && !caminho.startsWith('/api/auth/')) aoExpirar?.()

  throw new ErroApi(res.status, problema)
}

export const api = {
  get: <T>(caminho: string) => requisitar<T>('GET', caminho),
  post: <T>(caminho: string, corpo?: unknown) => requisitar<T>('POST', caminho, corpo),
  put: <T>(caminho: string, corpo?: unknown) => requisitar<T>('PUT', caminho, corpo),
  patch: <T>(caminho: string, corpo?: unknown) => requisitar<T>('PATCH', caminho, corpo),
  delete: <T = void>(caminho: string) => requisitar<T>('DELETE', caminho),
}
