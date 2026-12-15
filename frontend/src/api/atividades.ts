import { requisitar } from './http'

export type Categoria = 'ESTUDO' | 'LEITURA' | 'PROJETO'
export type Unidade = 'SALAS' | 'AULAS' | 'PAGINAS'

export type Atividade = {
  id: number
  categoria: Categoria
  nome: string
  unidade: Unidade | null
  total: number | null
  feito: number
  estimativaMinutos: number | null
  concluida: boolean
  minutosRegistrados: number
}

export type NovaAtividade = {
  categoria: Categoria
  nome: string
  unidade?: Unidade
  total?: number
  estimativaHoras?: number
}

export const listarAtividades = () => requisitar<Atividade[]>('/api/atividades')

export const listarAtividadesAtivas = () =>
  requisitar<Atividade[]>('/api/atividades?concluida=false')

export const criarAtividade = (dados: NovaAtividade) =>
  requisitar<Atividade>('/api/atividades', 'POST', dados)

export const editarAtividade = (id: number, dados: { nome?: string; total?: number }) =>
  requisitar<Atividade>(`/api/atividades/${id}`, 'PATCH', dados)
