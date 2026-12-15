import type { Resumo } from './api/resumo'
import { RANKS } from './ranks'

export function dadosDoHeroi(r: Resumo) {
  const rank = RANKS[Math.min(r.rank.indice, RANKS.length - 1)]
  const xpPct = Math.round((100 * r.xpNoNivel) / r.xpDoNivel)
  const faltam = r.xpDoNivel - r.xpNoNivel
  return {
    rank,
    xpPct,
    xpRotulo: `${r.xpNoNivel} / ${r.xpDoNivel} XP`,
    xpProximo: `${faltam} XP para ${r.nivel < RANKS.length ? `virar ${RANKS[r.nivel].titulo}` : `o nível ${r.nivel + 1}`}`,
  }
}
