import type { Categoria, Unidade } from './atividades'
import { requisitar } from './http'

export type Registro = {
  id: number
  atividadeId: number
  atividadeNome: string
  categoria: Categoria
  atividadeUnidade: Unidade | null
  data: string
  minutos: number
  paginas: number
  unidades: number
  nota: string | null
  bonusXp: number
  /** Só vêm preenchidos na resposta do registro novo. */
  missoesCumpridas: Categoria[]
  circuitosGanhos: number
}

export type Previa = { xp: number; bonus: number; circuitos: number }

export const buscarPrevia = (categoria: Categoria, minutos: number, paginas: number) =>
  requisitar<Previa>(`/api/registros/previa?categoria=${categoria}&minutos=${minutos}&paginas=${paginas}`)

export type NovoRegistro = {
  atividadeId: number
  minutos: number
  unidadesConcluidas?: number
  paginaAtual?: number
}

export const registrosDoDia = (dia: string) =>
  requisitar<Registro[]>(`/api/registros?dia=${dia}`)

export const registrosDoMes = (mes: string) =>
  requisitar<Registro[]>(`/api/registros?mes=${mes}`)

export const criarRegistro = (dados: NovoRegistro) =>
  requisitar<Registro>('/api/registros', 'POST', dados)

export const editarRegistro = (id: number, dados: { minutos?: number; nota: string }) =>
  requisitar<Registro>(`/api/registros/${id}`, 'PATCH', dados)