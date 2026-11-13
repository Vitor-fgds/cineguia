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
}
