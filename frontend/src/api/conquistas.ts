import { requisitar } from './http'

export type Conquista = {
  id: string
  nome: string
  descricao: string
  dificuldade: string
  meta: number
  unidade: string | null
  formato: string | null
  atual: number
  porcentagem: number
  desbloqueadaEm: string | null
}

export type Conquistas = { total: number; desbloqueadas: Conquista[]; bloqueadas: Conquista[] }

export type AvisoDeConquista = { id: string; nome: string; descricao: string }

export const buscarConquistas = () => requisitar<Conquistas>('/api/conquistas')

export const conquistasNovas = () => requisitar<AvisoDeConquista[]>('/api/conquistas/novas')

export const marcarAvisadas = (ids: string[]) => requisitar<void>('/api/conquistas/avisadas', 'POST', { ids })
