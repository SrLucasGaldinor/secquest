// Funções de exibição portadas do protótipo, sem Intl. Nenhuma regra do app mora aqui.
import type { Atividade, Categoria } from './api/atividades'

export const MESES_CURTOS = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez']
export const MESES_COMPLETOS = [
  'janeiro', 'fevereiro', 'março', 'abril', 'maio', 'junho',
  'julho', 'agosto', 'setembro', 'outubro', 'novembro', 'dezembro',
]
export const DIAS_CURTOS = ['dom', 'seg', 'ter', 'qua', 'qui', 'sex', 'sáb']

export function pad(n: number): string {
  return n < 10 ? `0${n}` : `${n}`
}

/** 0 min, 59 min, 1h, 1h 05min. */
export function fmtMin(m: number): string {
  if (m < 60) return `${m} min`
  const h = Math.floor(m / 60)
  const r = m % 60
  return r ? `${h}h ${pad(r)}min` : `${h}h`
}

/** O dia anterior de uma data AAAA-MM-DD, sem depender do fuso do aparelho. */
export function diaAnterior(chave: string): string {
  const [a, m, d] = chave.split('-').map(Number)
  const t = new Date(Date.UTC(a, m - 1, d - 1))
  return `${t.getUTCFullYear()}-${pad(t.getUTCMonth() + 1)}-${pad(t.getUTCDate())}`
}

/** "Hoje", "Ontem" ou "qua, 16 dez". */
export function dateLabel(chave: string, hoje: string, ontem: string): string {
  if (chave === hoje) return 'Hoje'
  if (chave === ontem) return 'Ontem'
  const [a, m, d] = chave.split('-').map(Number)
  const dia = new Date(a, m - 1, d)
  return `${DIAS_CURTOS[dia.getDay()]}, ${d} ${MESES_CURTOS[m - 1]}`
}

/** "Dezembro de 2026" a partir do índice do mês (ano * 12 + mês). */
export function tituloDoMes(indice: number): string {
  const ano = Math.floor(indice / 12)
  const nome = MESES_COMPLETOS[indice % 12]
  return `${nome.charAt(0).toUpperCase()}${nome.slice(1)} de ${ano}`
}

export type Cat = 'estudo' | 'leitura' | 'projeto'

export const catDe = (c: Categoria): Cat => c.toLowerCase() as Cat

/** Unidade escrita na tela: Leitura é sempre "Pgs"; Estudo, "salas" ou "aulas". */
export function unitOf(a: Pick<Atividade, 'categoria' | 'unidade'>): string {
  if (a.categoria === 'LEITURA') return 'Pgs'
  return a.unidade === 'AULAS' ? 'aulas' : 'salas'
}

export function unitN(n: number, a: Pick<Atividade, 'categoria' | 'unidade'>): string {
  const u = unitOf(a)
  if (n !== 1) return u
  return u === 'salas' ? 'sala' : u === 'aulas' ? 'aula' : u
}

/** O texto do progresso gravado na sessão: "+2 salas", "+12 Pgs". */
export function textoDaSessao(
  s: { unidades: number; paginas: number },
  a: Pick<Atividade, 'categoria' | 'unidade'>,
): string {
  if (s.unidades > 0) return `+${s.unidades} ${unitN(s.unidades, a)}`
  if (s.paginas > 0) return `+${s.paginas} ${unitN(s.paginas, a)}`
  return ''
}

export type Escolha = { units: number; page: string | null }

export type Efeito = { delta: number; done: number; finishNow: boolean }

/** O que a sessão em andamento vai aplicar na atividade (Estudo e Leitura). */
export function progEff(a: Atividade, escolha: Escolha | null): Efeito {
  const total = a.total ?? 0
  if (a.categoria === 'ESTUDO') {
    const u = Math.max(0, Math.min(escolha ? escolha.units : 0, total - a.feito))
    return { delta: u, done: a.feito + u, finishNow: a.feito + u >= total }
  }
  if (a.categoria === 'LEITURA') {
    let pg = escolha && escolha.page !== null && escolha.page !== '' ? parseInt(escolha.page, 10) : a.feito
    if (Number.isNaN(pg)) pg = a.feito
    pg = Math.max(a.feito, Math.min(total, pg))
    return { delta: pg - a.feito, done: pg, finishNow: pg >= total }
  }
  return { delta: 0, done: 0, finishNow: false }
}

/** Texto da direita da linha de uma atividade (Missões e Concluídas). */
export function textoDoProgresso(a: Atividade): string {
  if (a.categoria === 'PROJETO') {
    return a.estimativaMinutos
      ? `${fmtMin(a.minutosRegistrados)} / ${fmtMin(a.estimativaMinutos)}`
      : fmtMin(a.minutosRegistrados)
  }
  return `${a.feito}/${a.total} ${unitOf(a)}`
}

export function porcentagem(a: Atividade): number {
  if (a.concluida) return 100
  if (a.categoria === 'PROJETO') {
    const est = a.estimativaMinutos ?? 0
    return est ? Math.min(100, Math.round((100 * a.minutosRegistrados) / est)) : 0
  }
  return Math.min(100, Math.round((100 * a.feito) / (a.total ?? 1)))
}

export const passouDoEstimado = (a: Atividade): boolean =>
  a.categoria === 'PROJETO' &&
  (a.estimativaMinutos ?? 0) > 0 &&
  a.minutosRegistrados > (a.estimativaMinutos ?? 0) &&
  !a.concluida

export function relogio(segundos: number): string {
  return `${pad(Math.floor(segundos / 3600))}:${pad(Math.floor((segundos % 3600) / 60))}:${pad(segundos % 60)}`
}

/** "3 min" no plural certo para contagens: 1 atividade, 2 atividades. */
export const plural = (n: number, singular: string, pluralTxt: string): string =>
  `${n} ${n === 1 ? singular : pluralTxt}`

export const RING_CIRC = 2 * Math.PI * 52

/** Estado da ofensiva para a tela: OK (registrou hoje), DESCANSO, ALERTA (em risco) ou INATIVA. */
export function estadoDaOfensiva(o: {
  atual: number
  registrouHoje: boolean
  descansoHoje: boolean
}): 'ok' | 'descanso' | 'alerta' | 'inativa' {
  if (o.registrouHoje) return 'ok'
  if (o.descansoHoje) return 'descanso'
  if (o.atual > 0) return 'alerta'
  return 'inativa'
}

/** Texto de apoio do progresso da sessão (Estudo e Leitura). */
export function legendaDoProgresso(a: Atividade, e: Efeito): string {
  const total = a.total ?? 0
  if (a.categoria === 'ESTUDO') {
    return `> ${e.done}/${total} ${unitOf(a)}${e.finishNow ? ' · conclui a atividade ao salvar' : ` · faltam ${total - e.done}`}`
  }
  return `> ${e.done}/${total} Pgs${e.delta > 0 ? ` · +${e.delta} nesta sessão` : ''}${e.finishNow ? ' · conclui o livro ao salvar' : ''}`
}

/** Frase do alerta de ofensiva: quanto falta para o fim do dia do servidor. */
export function textoDaContagem(msRestante: number): string {
  const h = Math.floor(msRestante / 3600000)
  const m = Math.floor((msRestante % 3600000) / 60000)
  return `Registre algo em ${h}h ${pad(m)}min ou ela zera.`
}
