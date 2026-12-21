import { requisitar } from './http'

export type BadgeNaLoja = { id: string; nome: string; preco: number; adquirido: boolean; equipado: boolean }

export type Bonus = {
  id: string
  nome: string
  multiplicador: number
  horas: number
  preco: number
  ofensivaMinima: number
}

export type Loja = {
  saldo: number
  ofensiva: number
  comprasNaSemana: number
  limiteDaSemana: number
  limiteNormal: number
  limiteAlto: number
  ofensivaDoLimiteAlto: number
  equipado: { id: string; nome: string } | null
  grupos: { id: string; nome: string; badges: BadgeNaLoja[] }[]
  bonus: Bonus[]
  fila: { id: number; nome: string; restanteMinutos: number; totalMinutos: number }[]
}

export const buscarLoja = () => requisitar<Loja>('/api/loja')

/** As quatro ações devolvem a Loja atualizada. */
export const acaoDoBadge = (id: string, acao: 'comprar' | 'equipar' | 'remover') =>
  requisitar<Loja>(`/api/loja/badges/${id}/${acao}`, 'POST')

export const comprarBonus = (id: string) => requisitar<Loja>(`/api/loja/bonus/${id}/comprar`, 'POST')
