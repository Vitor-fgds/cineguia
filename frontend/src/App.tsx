import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router'
import { FocoNaRota } from './componentes/FocoNaRota'
import { LayoutAdmin } from './componentes/LayoutAdmin'
import { LayoutPublico } from './componentes/LayoutPublico'
import { RotaProtegida } from './componentes/RotaProtegida'
import { SessaoExpira } from './componentes/SessaoExpira'
import Catalogo from './paginas/publico/Catalogo'
import Filme from './paginas/publico/Filme'
import Genero from './paginas/publico/Genero'
import Generos from './paginas/publico/Generos'
import Inicio from './paginas/publico/Inicio'
import NaoEncontrada from './paginas/publico/NaoEncontrada'
import Sobre from './paginas/publico/Sobre'

// O visitante não baixa o código do painel.
const Login = lazy(() => import('./paginas/admin/Login'))
const Painel = lazy(() => import('./paginas/admin/Painel'))
const Filmes = lazy(() => import('./paginas/admin/Filmes'))
const FormFilme = lazy(() => import('./paginas/admin/FormFilme'))
const GenerosAdmin = lazy(() => import('./paginas/admin/Generos'))
const Classificacoes = lazy(() => import('./paginas/admin/Classificacoes'))
// Vitrine dos componentes: a rota só existe em desenvolvimento e sai do build de produção.
const ComponentesDev = import.meta.env.DEV ? lazy(() => import('./paginas/dev/ComponentesDev')) : null

function focarConteudo(e: React.MouseEvent<HTMLAnchorElement>) {
  e.preventDefault()
  document.getElementById('conteudo')?.focus()
}

export default function App() {
  return (
    <>
      <a className="pular" href="#conteudo" onClick={focarConteudo}>Pular para o conteúdo</a>
      <SessaoExpira />
      <FocoNaRota />
      <Suspense fallback={<p className="container secao mudo" role="status">Carregando…</p>}>
        <Routes>
          <Route element={<LayoutPublico />}>
            <Route index element={<Inicio />} />
            <Route path="filmes" element={<Catalogo />} />
            <Route path="filmes/:id" element={<Filme />} />
            <Route path="generos" element={<Generos />} />
            <Route path="generos/:id" element={<Genero />} />
            <Route path="sobre" element={<Sobre />} />
            {ComponentesDev && <Route path="componentes-dev" element={<ComponentesDev />} />}
            <Route path="*" element={<NaoEncontrada />} />
          </Route>
          <Route path="admin/login" element={<Login />} />
          <Route element={<RotaProtegida />}>
            <Route element={<LayoutAdmin />}>
              <Route path="admin" element={<Painel />} />
              <Route path="admin/filmes" element={<Filmes />} />
              <Route path="admin/filmes/novo" element={<FormFilme />} />
              <Route path="admin/filmes/:id/editar" element={<FormFilme />} />
              <Route path="admin/generos" element={<GenerosAdmin />} />
              <Route path="admin/classificacoes" element={<Classificacoes />} />
            </Route>
          </Route>
        </Routes>
      </Suspense>
    </>
  )
}
