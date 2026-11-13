import { Outlet } from 'react-router'
import { Rodape } from './Rodape'
import { Topo } from './Topo'

export function LayoutPublico() {
  return (
    <>
      <Topo />
      <main id="conteudo" tabIndex={-1}><Outlet /></main>
      <Rodape />
    </>
  )
}
