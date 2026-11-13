/** Tipos da API (espelham os DTOs do backend). */

export interface Referencia { id: number, nome: string }

export interface FilmeResumo {
  id: number
  titulo: string
  anoLancamento: number
  imagemUrl: string | null
  classificacao: Referencia
  generos: Referencia[]
  nota: number | null
  duracaoMin: number | null
  linkStreaming: string
}

export interface Pagina<T> {
  itens: T[]
  pagina: number
  tamanho: number
  totalItens: number
  totalPaginas: number
}

export interface Genero { id: number, nome: string, qtdFilmes: number }

export interface Admin { id: number, nome: string, email: string }

/** Corpo de erro da API (RFC 9457). `errors` traz a mensagem de cada campo inválido. */
export interface ProblemDetail {
  status?: number
  title?: string
  detail?: string
  errors?: Record<string, string>
  /** Só no 409 de gênero/classificação em uso (RN06). */
  qtdFilmes?: number
}

export interface Classificacao { id: number, nome: string, descricao: string | null, qtdFilmes: number }

export interface FilmeDetalhe {
  id: number
  titulo: string
  anoLancamento: number
  imagemUrl: string | null
  classificacao: Referencia
  generos: Referencia[]
  sinopse: string
  duracaoMin: number | null
  linkStreaming: string
  plataforma: string | null
  nota: number | null
}

export type Ordem = 'titulo' | 'ano' | 'nota'

export interface FilmeRecente {
  id: number
  titulo: string
  anoLancamento: number
  imagemUrl: string | null
  classificacao: Referencia
  generos: Referencia[]
  criadoEm: string
}

export interface Painel {
  filmes: number
  filmesNoMes: number
  generos: number
  generosSemFilme: number
  classificacoes: number
  administradores: number
  recentes: FilmeRecente[]
}

/** Dados do filme como o formulário de edição os usa. `minhaNota` é a avaliação do admin logado. */
export interface FilmeFormulario {
  id: number
  titulo: string
  anoLancamento: number
  duracaoMin: number | null
  sinopse: string
  imagemUrl: string
  linkStreaming: string
  plataforma: string | null
  classificacaoId: number
  generoIds: number[]
  criadoEm: string
  atualizadoEm: string
  minhaNota: number | null
}

export interface FilmeRequest {
  titulo: string
  anoLancamento: number
  duracaoMin: number | null
  sinopse: string
  imagemUrl: string
  linkStreaming: string
  plataforma: string | null
  generoIds: number[]
  classificacaoId: number
  nota: number | null
}
