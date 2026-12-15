import { requisitar } from './http'

export const usarBloqueio = () => requisitar<{ data: string }>('/api/descansos', 'POST')

export const descansosDoMes = (mes: string) =>
  requisitar<string[]>(`/api/descansos?mes=${mes}`)
