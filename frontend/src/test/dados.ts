import type { Admin, Classificacao, FilmeDetalhe, FilmeFormulario, FilmeResumo, Genero } from '../api/tipos'

export const generos: Genero[] = [
  { id: 1, nome: 'Drama', qtdFilmes: 2 },
  { id: 2, nome: 'Ficção científica', qtdFilmes: 1 },
  { id: 3, nome: 'Animação', qtdFilmes: 1 },
]

export const classificacoes: Classificacao[] = [
  { id: 1, nome: 'Livre', descricao: 'Para todos os públicos.', qtdFilmes: 2 },
  { id: 2, nome: '14', descricao: 'Não recomendado para menores de 14 anos.', qtdFilmes: 1 },
]

const ref = (lista: { id: number, nome: string }[], id: number) => lista.find((x) => x.id === id)!

function resumo(id: number, titulo: string, ano: number, generoIds: number[], classificacaoId: number): FilmeResumo {
  return {
    id, titulo, anoLancamento: ano, imagemUrl: null, nota: 8, duracaoMin: 120, linkStreaming: 'https://plataforma.com/filme',
    classificacao: ref(classificacoes, classificacaoId), generos: generoIds.map((g) => ref(generos, g)),
  }
}

export const filmes: FilmeResumo[] = [
  resumo(1, 'Interestelar', 2014, [2, 1], 2),
  resumo(2, 'A Viagem de Chihiro', 2001, [3], 1),
  resumo(3, 'Ainda Estou Aqui', 2024, [1], 2),
]

export const detalhe = (id: number): FilmeDetalhe => {
  const f = filmes.find((x) => x.id === id)!
  return { ...f, sinopse: 'Uma sinopse de teste.', plataforma: 'Plataforma' }
}

export const formulario = (id: number): FilmeFormulario => {
  const f = detalhe(id)
  return {
    id, titulo: f.titulo, anoLancamento: f.anoLancamento, duracaoMin: f.duracaoMin, sinopse: f.sinopse,
    imagemUrl: 'https://exemplo.com/capa.jpg', linkStreaming: f.linkStreaming, plataforma: f.plataforma,
    classificacaoId: f.classificacao.id, generoIds: f.generos.map((g) => g.id), criadoEm: '2026-01-01T10:00:00', atualizadoEm: '2026-01-01T10:00:00', minhaNota: 8,
  }
}

export const admin: Admin = { id: 1, nome: 'Maria Silva', email: 'maria@cineguia.com' }
