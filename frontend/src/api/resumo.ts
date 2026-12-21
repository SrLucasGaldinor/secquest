import type { Categoria } from './atividades'
import { requisitar } from './http'

export type DiaDaSemana = { data: string; registrou: boolean; descanso: boolean }

export type Missao = {
  categoria: Categoria
  tipo: 'MINUTOS' | 'PAGINAS'
  meta: number
  atual: number
  cumprida: boolean
}

export type Missoes = {
  data: string
  circuitos: number
  itens: Missao[]
  /** O dia já foi creditado: os circuitos estão garantidos. */
  diaPerfeito: boolean
  circuitosMinimo: number
  circuitosMaximo: number
}

export type Resumo = {
  hoje: string
  /** Instante (ISO) em que o dia do app termina: meia-noite em São Paulo. */
  fimDoDia: string
  minutosHoje: number
  xpTotal: number
  nivel: number
  xpNoNivel: number
  xpDoNivel: number
  rank: { indice: number; titulo: string }
  ofensiva: {
    atual: number
    melhor: number
    registrouHoje: boolean
    descansoHoje: boolean
    bloqueioDisponivel: boolean
    podeUsarBloqueio: boolean
  }
  semana: { dias: DiaDaSemana[]; minutos: number }
  totais: {
    minutosTotal: number
    minutosEstudo: number
    minutosLeitura: number
    minutosProjeto: number
    diasComRegistro: number
    /** Primeiro dia com registro ou descanso; limita o calendário. */
    primeiroDia: string | null
  }
  /** Saldo de circuitos. */
  circuitos: number
  badgeEquipado: { id: string; nome: string } | null
  diasPerfeitos: number
  missoes: Missoes
}

export const buscarResumo = () => requisitar<Resumo>('/api/resumo')