import { useRef, useState, type DragEvent } from 'react'
import { useEnviarCapa } from '../api/admin'
import { ErroApi } from '../api/cliente'

export const LIMITE_CAPA = 2 * 1024 * 1024
const TIPOS = ['image/jpeg', 'image/png', 'image/webp']
const MSG_TIPO = 'Use uma imagem JPG, PNG ou WebP.'
const MSG_TAMANHO = 'A imagem passa de 2 MB. Escolha um arquivo menor.'

interface Props {
  /** Já existe uma capa enviada (`/uploads/…`) neste filme. */
  enviada: boolean
  /** Erro de validação do formulário (capa vazia), mostrado no lugar do erro de envio. */
  erroFormulario?: string
  aoEnviar: (url: string) => void
}

/** Zona de envio da capa: clique ou arraste; confere tipo e tamanho e envia na hora (RF19). */
export function ZonaEnvio({ enviada, erroFormulario, aoEnviar }: Props) {
  const enviar = useEnviarCapa()
  const entrada = useRef<HTMLInputElement>(null)
  const [arrastando, setArrastando] = useState(false)
  const [nome, setNome] = useState<string | null>(null)
  const [erroEnvio, setErroEnvio] = useState<string | null>(null)

  function usar(arquivo: File | undefined) {
    if (!arquivo) return
    if (!TIPOS.includes(arquivo.type)) return setErroEnvio(MSG_TIPO)
    if (arquivo.size > LIMITE_CAPA) return setErroEnvio(MSG_TAMANHO)
    setErroEnvio(null)
    enviar.mutate(arquivo, {
      onSuccess: ({ url }) => { setNome(arquivo.name); aoEnviar(url) },
      onError: (e) => {
        if (e instanceof ErroApi && e.status === 415) setErroEnvio(MSG_TIPO)
        else if (e instanceof ErroApi && e.status === 413) setErroEnvio(MSG_TAMANHO)
        else setErroEnvio(e instanceof ErroApi ? e.detail : 'Não foi possível enviar a imagem. Tente de novo.')
      },
    })
  }

  function soltar(e: DragEvent<HTMLLabelElement>) {
    e.preventDefault()
    setArrastando(false)
    usar(e.dataTransfer.files[0])
  }
  function sobre(e: DragEvent<HTMLLabelElement>) {
    e.preventDefault()
    setArrastando(true)
  }

  const texto = enviar.isPending ? 'Enviando…'
    : nome ? `Arquivo escolhido: ${nome}`
    : enviada ? 'Imagem enviada. Clique para trocar.'
    : 'Clique para escolher a imagem ou arraste até aqui'
  const erro = erroEnvio ?? erroFormulario

  return (
    <div id="capa-arquivo">
      <label className={arrastando ? 'zona-envio arrastando' : 'zona-envio'} onDragEnter={sobre} onDragOver={sobre}
        onDragLeave={() => setArrastando(false)} onDrop={soltar}>
        <span aria-hidden="true" style={{ position: 'relative', display: 'block', width: 40, height: 40 }}>
          <span style={{ position: 'absolute', left: 0, bottom: 0, width: 30, height: 30, borderRadius: '50%', border: '5px solid #11242f' }} />
          <span style={{ position: 'absolute', right: 0, top: 0, width: 12, height: 12, background: '#e3a21a' }} />
        </span>
        <span style={{ fontWeight: 600 }} role="status">{texto}</span>
        <span className="t-small mudo">JPG, PNG ou WebP, até 2 MB. Proporção 2:3, como um cartaz.</span>
        <input ref={entrada} type="file" id="ff-arquivo" accept="image/jpeg,image/png,image/webp" className="sr-only"
          aria-invalid={erro ? true : undefined} aria-describedby={erro ? 'ff-capa-erro' : undefined}
          onChange={(e) => { usar(e.target.files?.[0]); e.target.value = '' }} />
      </label>
      {erro && <span className="campo__erro" id="ff-capa-erro">{erro}</span>}
    </div>
  )
}
