import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import App from './App'
import { ErroApi } from './api/cliente'
import { Avisos } from './componentes/Avisos'
import './styles/tokens.css'
import './styles/componentes.css'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60_000,
      // Erros 4xx (inclusive 401 e 404) não melhoram ao repetir.
      retry: (tentativas, erro) => !(erro instanceof ErroApi && erro.status >= 400 && erro.status < 500) && tentativas < 2,
    },
  },
})

createRoot(document.getElementById('raiz')!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Avisos>
          <App />
        </Avisos>
      </BrowserRouter>
    </QueryClientProvider>
  </StrictMode>,
)
