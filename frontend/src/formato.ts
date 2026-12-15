// Formatação para exibição. Nenhuma regra do app mora aqui.
import type { Atividade, Categoria, Unidade } from './api/atividades'
import type { Registro } from './api/registros'

export const CATEGORIAS: Record<Categoria, string> = {
  ESTUDO: 'Estudo',
  LEITURA: 'Leitura',
  PROJETO: 'Projeto',
}

export const UNIDADES: Record<Unidade, string> = {
  SALAS: 'salas',
  AULAS: 'aulas',
  PAGINAS: 'páginas',
}

export function duracao(minutos: number): string {
  if (minutos < 60) return `${minutos} min`
  const horas = Math.floor(minutos / 60)
  const resto = minutos % 60
  return resto ? `${horas} h ${resto} min` : `${horas} h`
}

export function relogio(segundos: number): string {
  const partes = [Math.floor(segundos / 3600), Math.floor(segundos / 60) % 60, segundos % 60]
  return partes.map((n) => String(n).padStart(2, '0')).join(':')
}

export const dias = (n: number) => (n === 1 ? '1 dia' : `${n} dias`)

// As datas vêm do servidor como AAAA-MM-DD. Em UTC elas não mudam de dia no aparelho.
const dataPorExtenso = new Intl.DateTimeFormat('pt-BR', {
  timeZone: 'UTC',
  weekday: 'short',
  day: 'numeric',
  month: 'short',
})
const mesPorExtenso = new Intl.DateTimeFormat('pt-BR', {
  timeZone: 'UTC',
  month: 'long',
  year: 'numeric',
})

export const dataCurta = (data: string) => dataPorExtenso.format(new Date(`${data}T00:00:00Z`))

export const nomeDoMes = (mes: string) => mesPorExtenso.format(new Date(`${mes}-01T00:00:00Z`))

export function detalheDoRegistro(registro: Registro): string {
  const partes = [CATEGORIAS[registro.categoria], duracao(registro.minutos)]
  if (registro.paginas) partes.push(`${registro.paginas} pág.`)
  if (registro.unidades) partes.push(`${registro.unidades} concluída(s)`)
  return partes.join(' · ')
}

export function textoDoProgresso(a: Atividade): string {
  if (a.categoria === 'PROJETO') {
    const feito = duracao(a.minutosRegistrados)
    return a.estimativaMinutos ? `${feito} / ${duracao(a.estimativaMinutos)}` : feito
  }
  return `${a.feito} / ${a.total} ${a.unidade ? UNIDADES[a.unidade] : ''}`
}
