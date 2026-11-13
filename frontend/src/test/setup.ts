import '@testing-library/jest-dom/vitest'
import { cleanup, configure } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { estado, servidor } from './servidor'

// O fetch do Node só aceita URL absoluta; o app chama `/api/...` (mesma origem no navegador).
const fetchOriginal = globalThis.fetch
globalThis.fetch = (entrada, init) =>
  fetchOriginal(typeof entrada === 'string' && entrada.startsWith('/') ? new URL(entrada, window.location.origin) : entrada, init)

// Telas de admin são carregadas sob demanda (lazy): o 1º import no Vitest pode passar de 1 s.
configure({ asyncUtilTimeout: 5000 })

// O jsdom não implementa rolagem.
Element.prototype.scrollIntoView = () => {}
window.scrollTo = () => {}

beforeAll(() => servidor.listen({ onUnhandledFrame: 'error' }))
afterEach(() => {
  cleanup()
  servidor.resetHandlers()
  estado.sessao = null
  document.cookie = 'XSRF-TOKEN=; max-age=0'
})
afterAll(() => servidor.close())
