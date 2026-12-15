// Estado do cronômetro, guardado só para sobreviver a recarregar a página. Não guarda regra alguma.
export type Cronometro = {
  atividadeId: number
  /** Instante (ms) em que a contagem atual começou; null quando pausado. */
  inicio: number | null
  /** Tempo das contagens anteriores à pausa, em ms. */
  acumulado: number
}

const CHAVE = 'secquest.cronometro'

export function lerCronometro(): Cronometro | null {
  try {
    const salvo = JSON.parse(localStorage.getItem(CHAVE) ?? 'null') as Cronometro | null
    return salvo && typeof salvo.atividadeId === 'number' ? salvo : null
  } catch {
    return null
  }
}

export function guardarCronometro(cronometro: Cronometro | null) {
  if (cronometro) localStorage.setItem(CHAVE, JSON.stringify(cronometro))
  else localStorage.removeItem(CHAVE)
}

export function segundosDecorridos({ inicio, acumulado }: Cronometro, agora: number): number {
  const corrente = inicio === null ? 0 : Math.max(0, agora - inicio)
  return Math.floor((acumulado + corrente) / 1000)
}
