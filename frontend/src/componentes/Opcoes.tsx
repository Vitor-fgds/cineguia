import { useClassificacoes } from '../api/classificacoes'
import { useGeneros } from '../api/generos'

/** `<option>` dos gêneros em ordem alfabética, com a opção "todos" no início. */
export function OpcoesGenero({ todos = 'Todos os gêneros' }: { todos?: string }) {
  const { data } = useGeneros()
  const lista = [...(data ?? [])].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'))
  return (
    <>
      <option value="">{todos}</option>
      {lista.map((g) => <option key={g.id} value={g.id}>{g.nome}</option>)}
    </>
  )
}

export function OpcoesClassificacao({ todos = 'Todas as classificações' }: { todos?: string }) {
  const { data } = useClassificacoes()
  return (
    <>
      <option value="">{todos}</option>
      {(data ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
    </>
  )
}
