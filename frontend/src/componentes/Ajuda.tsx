import { useEffect, useRef } from 'react'
import { useApp, type Ajuda } from '../contexto'
import { Fechar } from './Icones'

/** Botão (?) que abre o pop-up de ajuda. */
export function BotaoAjuda({ ajuda, canto = false }: { ajuda: Ajuda; canto?: boolean }) {
  const { mudar } = useApp()
  return (
    <button
      type="button"
      className={canto ? 'btn-ajuda btn-ajuda--canto' : 'btn-ajuda'}
      aria-haspopup="dialog"
      aria-label={`Ajuda: ${ajuda.titulo}`}
      onClick={() => mudar({ ajuda })}
    >
      <span className="ajuda-ponto">?</span>
    </button>
  )
}

/** Pop-up de ajuda: fecha pelo botão, pelo "Entendi", fora da janela e com Esc. */
export function PopupAjuda() {
  const { estado, mudar } = useApp()
  const ref = useRef<HTMLButtonElement>(null)
  const ajuda = estado.ajuda

  useEffect(() => {
    if (!ajuda) return
    ref.current?.focus()
    const aoTeclar = (e: KeyboardEvent) => {
      if (e.key === 'Escape') mudar({ ajuda: null })
    }
    document.addEventListener('keydown', aoTeclar)
    return () => document.removeEventListener('keydown', aoTeclar)
  }, [ajuda, mudar])

  if (!ajuda) return null
  const fechar = () => mudar({ ajuda: null })
  return (
    <div className="sobreposicao sobreposicao--ajuda" onClick={fechar}>
      <div
        className="janela janela--ajuda"
        role="dialog"
        aria-modal="true"
        aria-label={ajuda.titulo}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="janela-topo janela-topo--centro">
          <div className="ajuda-icone">?</div>
          <div className="ajuda-titulo">{ajuda.titulo}</div>
          <button ref={ref} type="button" className="btn-icone" aria-label="Fechar" onClick={fechar}>
            <Fechar />
          </button>
        </div>
        <div className="col g10">
          {ajuda.paragrafos.map((p) => (
            <div key={p} className="ajuda-texto">
              {p}
            </div>
          ))}
        </div>
        <button type="button" className="btn-entendi" onClick={fechar}>
          Entendi
        </button>
      </div>
    </div>
  )
}