import { createContext, useContext } from 'react'
import type { Atividade } from './api/atividades'
import type { Resumo } from './api/resumo'
import type { Cronometro } from './componentes/cronometro'
import type { Cat, Escolha } from './formato'

export type Flash = { tag: string; title: string; detail: string }

export type Rota =
  | 'missoes'
  | 'logs'
  | 'perfil'
  | 'registrar'
  | 'cronometro'
  | 'manual'
  | 'concluidas'
  | 'loja'
  | 'conquistas'

export type Aba = 'missoes' | 'logs' | 'perfil' | 'loja'

export type Ajuda = { titulo: string; paragrafos: string[] }

/** Estado de tela. As regras (XP, nível, ofensiva...) ficam no servidor; aqui só o que a tela está fazendo. */
export type Estado = {
  flash: Flash | null
  confirmaBloqueio: boolean
  confirmaDescarte: boolean
  ajuda: Ajuda | null
  lojaAba: 'badges' | 'xp'
  lojaAviso: { titulo: string; detalhe: string } | null
  cat: Cat
  atividadeId: number | null
  novoNome: string
  novoTotal: string
  novaUnidade: 'SALAS' | 'AULAS'
  minutos: string
  prog: (Escolha & { atividadeId: number }) | null
  calOff: number
  selDia: string | null
  detalheId: number | null
}

export const ESTADO_INICIAL: Estado = {
  flash: null,
  confirmaBloqueio: false,
  confirmaDescarte: false,
  ajuda: null,
  lojaAba: 'badges',
  lojaAviso: null,
  cat: 'estudo',
  atividadeId: null,
  novoNome: '',
  novoTotal: '',
  novaUnidade: 'SALAS',
  minutos: '30',
  prog: null,
  calOff: 0,
  selDia: null,
  detalheId: null,
}

export type Contexto = {
  estado: Estado
  mudar: (parte: Partial<Estado>) => void
  resumo: Resumo
  atividades: Atividade[]
  /** Busca de novo o resumo e as atividades. */
  recarregar: () => void
  /** Troca de tela sem mexer no resto do estado. */
  ir: (rota: Rota) => void
  /** Toque numa aba: também limpa o aviso, a confirmação do bloqueio e a ajuda. */
  irParaAba: (rota: Aba) => void
  cronometro: Cronometro | null
  mudarCronometro: (c: Cronometro | null) => void
  /** Relógio do aparelho, atualizado a cada 30 s (só para a contagem regressiva). */
  agora: number
}

export const AppContexto = createContext<Contexto | null>(null)

export function useApp(): Contexto {
  const c = useContext(AppContexto)
  if (!c) throw new Error('Contexto do app ausente.')
  return c
}