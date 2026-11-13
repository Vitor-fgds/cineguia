import { useCallback, useRef, useState, type ReactNode } from 'react'
import { Dialogo, type BotaoDialogo } from '../componentes/Dialogo'
import { plural } from '../utils/formatar'

interface Aberto { titulo: string, texto: ReactNode, botoes: BotaoDialogo<unknown>[] }

/**
 * Diálogo em forma de promessa, como no protótipo: `await abrir({...})` devolve o `valor` do botão
 * escolhido, ou `null` com Esc / clique fora. Renderize `{dialogo}` no JSX da tela.
 */
export function useDialogo() {
  const [aberto, setAberto] = useState<Aberto | null>(null)
  const resolver = useRef<((v: unknown) => void) | null>(null)

  const abrir = useCallback(<V,>(d: { titulo: string, texto: ReactNode, botoes: BotaoDialogo<V>[] }) =>
    new Promise<V | null>((resolve) => {
      resolver.current = resolve as (v: unknown) => void
      setAberto(d as Aberto)
    }), [])

  const dialogo = aberto && (
    <Dialogo titulo={aberto.titulo} texto={aberto.texto} botoes={aberto.botoes}
      aoEscolher={(v) => { setAberto(null); resolver.current?.(v) }} />
  )

  /** Exclusão com confirmação (RN07). `extra` completa a frase, ex.: "do catálogo e deixará de aparecer para os visitantes. ". */
  const confirmarExclusao = useCallback((oQue: string, nome: string, extra = '') =>
    abrir<boolean>({
      titulo: `Excluir ${oQue}?`,
      texto: <><strong>{nome}</strong> será removid{oQue === 'classificação' ? 'a' : 'o'} {extra}Esta ação não pode ser desfeita.</>,
      botoes: [{ rotulo: 'Sim, excluir', classe: 'btn--perigo', valor: true }, { rotulo: 'Cancelar', classe: 'btn--contorno', valor: false }],
    }).then((v) => v === true), [abrir])

  /** Gênero/classificação com filmes vinculados (RN06): explica e oferece ver os filmes. */
  const naoPodeExcluir = useCallback((artigo: 'O' | 'A', oQue: string, nome: string, qtd: number, para: string) =>
    abrir<string | false>({
      titulo: 'Não é possível excluir',
      texto: <>{artigo === 'O' ? 'O' : 'A'} {oQue} <strong>{nome}</strong> tem {plural(qtd, 'filme vinculado', 'filmes vinculados')}. Troque {artigo === 'O' ? 'o' : 'a'} {oQue} desses filmes antes de excluí-{artigo === 'O' ? 'lo' : 'la'}.</>,
      botoes: [{ rotulo: 'Ver os filmes', para, valor: 'ver' }, { rotulo: 'Entendi', classe: 'btn--contorno', valor: false }],
    }), [abrir])

  return { dialogo, abrir, confirmarExclusao, naoPodeExcluir }
}
