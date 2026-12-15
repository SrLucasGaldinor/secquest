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
  sessoes: number
  /** AAAA-MM-DD; nula enquanto não há sessão. */
  ultimaSessao: string | null
}

export type Sessao = {
  id: number
  data: string
  minutos: number
  unidades: number
  paginas: number
  nota: string | null
}

export type DetalheDaAtividade = {
  atividade: Atividade
  sessoesRecentes: Sessao[]
}

export type NovaAtividade = {
  categoria: Categoria
  nome: string
  unidade?: Unidade
  total?: number
  estimativaHoras?: number
}

export const listarAtividades = () => requisitar<Atividade[]>('/api/atividades')

export const detalharAtividade = (id: number) =>
  requisitar<DetalheDaAtividade>(`/api/atividades/${id}`)

export const criarAtividade = (dados: NovaAtividade) =>
  requisitar<Atividade>('/api/atividades', 'POST', dados)

export const editarAtividade = (
  id: number,
  dados: { nome?: string; total?: number; concluida?: boolean },
) => requisitar<Atividade>(`/api/atividades/${id}`, 'PATCH', dados)