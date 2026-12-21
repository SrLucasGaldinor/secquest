// Textos da Loja e das conquistas, como o protótipo os monta. Só exibição: nada aqui decide regra.
import type { BadgeNaLoja, Bonus, Loja } from './api/loja'
import type { Conquista } from './api/conquistas'
import { fmtMin, MESES_CURTOS } from './formato'

/** "hoje" ou "14 dez 2026". */
export function fullDay(chave: string, hoje: string): string {
  if (chave === hoje) return 'hoje'
  const p = chave.split('-')
  return `${Number(p[2])} ${MESES_CURTOS[Number(p[1]) - 1]} ${p[0]}`
}

export function botaoDoBadge(b: BadgeNaLoja, saldo: number): string {
  if (b.equipado) return 'Remover'
  if (b.adquirido) return 'Equipar'
  return saldo >= b.preco ? 'Comprar' : `Faltam ${b.preco - saldo}`
}

export function botaoDoBonus(b: Bonus, loja: Pick<Loja, 'ofensiva' | 'comprasNaSemana' | 'limiteDaSemana' | 'saldo'>): string {
  if (loja.ofensiva < b.ofensivaMinima) return `Exige ${b.ofensivaMinima} dias`
  if (loja.comprasNaSemana >= loja.limiteDaSemana) return 'Limite da semana'
  if (loja.saldo < b.preco) return `Faltam ${b.preco - loja.saldo}`
  return 'Comprar'
}

export function progressoDaConquista(c: Pick<Conquista, 'formato' | 'atual' | 'meta' | 'unidade'>): string {
  return c.formato === 'min'
    ? `${fmtMin(c.atual)} / ${fmtMin(c.meta)}`
    : `${c.atual}/${c.meta}${c.unidade ? ` ${c.unidade}` : ''}`
}

export const temBarra = (c: Pick<Conquista, 'desbloqueadaEm' | 'meta'>): boolean => !c.desbloqueadaEm && c.meta > 1

export function rodapeDaConquista(c: Conquista, hoje: string): string {
  const situacao = c.desbloqueadaEm
    ? `Desbloqueada ${c.desbloqueadaEm === hoje ? 'hoje' : `em ${fullDay(c.desbloqueadaEm, hoje)}`}`
    : temBarra(c)
      ? `${progressoDaConquista(c)} · ${c.porcentagem}%`
      : 'Bloqueada'
  return `${c.dificuldade.toUpperCase()} · ${situacao}`
}
