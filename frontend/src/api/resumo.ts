import { requisitar } from './http'

export type Resumo = {
  hoje: string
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
}

export const buscarResumo = () => requisitar<Resumo>('/api/resumo')

export const buscarTitulos = () => requisitar<string[]>('/api/titulos')
