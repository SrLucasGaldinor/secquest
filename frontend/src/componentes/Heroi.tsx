import type { Resumo } from '../api/resumo'
import { avatarDoRank } from '../arte'
import { dadosDoHeroi } from '../heroi'
import { RING_CIRC } from '../formato'
import { Barra } from './Barra'

/** Anel de XP com o avatar do rank e o selo do nível. */
export function Anel({ resumo, grande = false }: { resumo: Resumo; grande?: boolean }) {
  const { rank, xpPct } = dadosDoHeroi(resumo)
  const arco = ((RING_CIRC * xpPct) / 100).toFixed(1)
  return (
    <div className={`anel ${grande ? 'anel--p' : 'anel--m'}`}>
      <svg width={grande ? 176 : 120} height={grande ? 176 : 120} viewBox="0 0 120 120" aria-hidden="true">
        <circle cx="60" cy="60" r="52" fill="none" stroke="#1f2a36" strokeWidth="6" />
        <circle
          cx="60"
          cy="60"
          r="52"
          fill="none"
          stroke="#3ddc84"
          strokeWidth="6"
          transform="rotate(-90 60 60)"
          strokeDasharray={`${arco} ${RING_CIRC.toFixed(1)}`}
        />
      </svg>
      <img src={avatarDoRank(resumo.rank.indice)} alt="" />
      <div className="anel-chip">
        <div className="selo-nivel" style={{ '--rank': rank.cor } as React.CSSProperties}>
          LVL {resumo.nivel}
        </div>
      </div>
    </div>
  )
}

export function BarraDeXp({ resumo }: { resumo: Resumo }) {
  return <Barra pct={dadosDoHeroi(resumo).xpPct} altura={10} cor="verde" listras />
}