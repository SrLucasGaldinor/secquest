import { useSyncExternalStore } from 'react'
import { Atividades } from './telas/Atividades'
import { Heroi } from './telas/Heroi'
import { Historico } from './telas/Historico'
import { Hoje } from './telas/Hoje'
import { Registrar } from './telas/Registrar'

// Navegação por abas com o "#" do endereço: recarregar e o botão voltar funcionam sem biblioteca.
const TELAS = [
  { id: 'hoje', nome: 'Hoje', Tela: Hoje },
  { id: 'registrar', nome: 'Registrar', Tela: Registrar },
  { id: 'historico', nome: 'Histórico', Tela: Historico },
  { id: 'atividades', nome: 'Atividades', Tela: Atividades },
  { id: 'heroi', nome: 'Herói', Tela: Heroi },
]

function assinar(avisar: () => void) {
  window.addEventListener('hashchange', avisar)
  return () => window.removeEventListener('hashchange', avisar)
}

export default function App() {
  const endereco = useSyncExternalStore(assinar, () => window.location.hash)
  const atual = TELAS.find((t) => `#${t.id}` === endereco) ?? TELAS[0]

  return (
    <>
      <header className="topo">
        <h1>
          SecQuest<span aria-hidden="true">_</span>
        </h1>
        <nav aria-label="Telas">
          {TELAS.map((t) => (
            <a key={t.id} href={`#${t.id}`} aria-current={t.id === atual.id ? 'page' : undefined}>
              {t.nome}
            </a>
          ))}
        </nav>
      </header>
      <main className="tela">
        <atual.Tela />
      </main>
    </>
  )
}
