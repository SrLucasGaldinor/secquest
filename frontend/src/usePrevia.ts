import { useEffect, useState } from 'react'
import type { Categoria } from './api/atividades'
import { buscarPrevia, type Previa } from './api/registros'

/**
 * Prévia do XP calculada pelo servidor (minutos + bônus da Loja, e os circuitos que a sessão faria ganhar).
 * Pede de novo só quando os dados mudam; o atraso evita um pedido por tecla no campo manual.
 */
export function usePrevia(categoria: Categoria | null, minutos: number, paginas: number, atraso = 0): Previa | null {
  const valida = categoria !== null && minutos >= 1 && minutos <= 600
  const [previa, setPrevia] = useState<Previa | null>(null)

  useEffect(() => {
    if (!valida || categoria === null) return
    let atual = true
    const id = window.setTimeout(() => {
      buscarPrevia(categoria, minutos, paginas).then(
        (p) => atual && setPrevia(p),
        () => atual && setPrevia(null),
      )
    }, atraso)
    return () => {
      atual = false
      window.clearTimeout(id)
    }
  }, [valida, categoria, minutos, paginas, atraso])

  return valida ? previa : null
}
