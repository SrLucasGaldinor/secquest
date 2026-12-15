import { requisitar } from './http'

export type DiaDaSemana = { data: string; registrou: boolean; descanso: boolean }

export type Resumo = {
  hoje: string
  /** Instante (ISO) em que o dia do app termina: meia-noite em São Paulo. */
  fimDoDia: string
  xpPorMinuto: number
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
}

export const buscarResumo = () => requisitar<Resumo>('/api/resumo')