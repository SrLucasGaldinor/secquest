import type { Categoria } from './atividades'
import { requisitar } from './http'

export type Registro = {
  id: number
  atividadeId: number
  atividadeNome: string
  categoria: Categoria
  data: string
  minutos: number
  paginas: number
  unidades: number
  nota: string | null
}

export type NovoRegistro = {
  atividadeId: number
  minutos?: number
  nota?: string
  unidadesConcluidas?: number
  paginaAtual?: number
  concluirAtividade?: boolean
}

export const registrosDoDia = (dia: string) =>
  requisitar<Registro[]>(`/api/registros?dia=${dia}`)

export const registrosDoMes = (mes: string) =>
  requisitar<Registro[]>(`/api/registros?mes=${mes}`)

export const criarRegistro = (dados: NovoRegistro) =>
  requisitar<Registro>('/api/registros', 'POST', dados)

export const editarRegistro = (id: number, dados: { minutos?: number; nota: string }) =>
  requisitar<Registro>(`/api/registros/${id}`, 'PATCH', dados)
