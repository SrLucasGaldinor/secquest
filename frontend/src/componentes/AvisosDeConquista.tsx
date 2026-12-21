import { useCallback, useEffect, useState } from 'react'
import { marcarAvisadas, type AvisoDeConquista } from '../api/conquistas'
import { IMAGEM_DA_CONQUISTA } from '../arte/imagensDaLoja'

function Aviso({ aviso, dispensar }: { aviso: AvisoDeConquista; dispensar: (id: string) => void }) {
  useEffect(() => {
    const id = window.setTimeout(() => dispensar(aviso.id), 6500)
    return () => window.clearTimeout(id)
  }, [aviso.id, dispensar])

  return (
    <button type="button" className="toast" onClick={() => dispensar(aviso.id)}>
      <img src={IMAGEM_DA_CONQUISTA[aviso.id]} alt="" />
      <div className="toast-texto">
        <div className="toast-tag">Conquista desbloqueada</div>
        <div className="toast-nome">{aviso.nome}</div>
        <div className="toast-desc">{aviso.descricao}</div>
      </div>
    </button>
  )
}

/**
 * Avisos no topo. A conquista só é marcada como avisada depois que o aviso some (6,5 s ou toque):
 * se o app for fechado antes, ele volta na próxima abertura.
 */
export function AvisosDeConquista({ novas }: { novas: AvisoDeConquista[] }) {
  const [vistas, setVistas] = useState<string[]>([])
  const dispensar = useCallback((id: string) => {
    setVistas((v) => [...v, id])
    // Se falhar, o servidor continua com o aviso pendente e ele aparece de novo depois.
    marcarAvisadas([id]).catch(() => {})
  }, [])
  const visiveis = novas.filter((n) => !vistas.includes(n.id))
  if (visiveis.length === 0) return null
  return (
    <div className="toasts" role="status">
      {visiveis.map((n) => (
        <Aviso key={n.id} aviso={n} dispensar={dispensar} />
      ))}
    </div>
  )
}
