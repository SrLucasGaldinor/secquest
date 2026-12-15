import { useCallback, useEffect, useState } from 'react'

type Resposta<T> = { de: () => Promise<T>; dados?: T; erro?: string }

/**
 * Busca dados do servidor. `carregar` precisa ser estável (função de módulo ou useCallback).
 * Busca de novo ao voltar para a aba, para a tela não ficar no dia anterior.
 */
export function useDados<T>(carregar: () => Promise<T>) {
  const [resposta, setResposta] = useState<Resposta<T> | null>(null)
  const [versao, setVersao] = useState(0)
  const recarregar = useCallback(() => setVersao((v) => v + 1), [])

  useEffect(() => {
    let atual = true
    carregar().then(
      (dados) => atual && setResposta({ de: carregar, dados }),
      (e: Error) => atual && setResposta({ de: carregar, erro: e.message }),
    )
    return () => {
      atual = false
    }
  }, [carregar, versao])

  useEffect(() => {
    const aoVoltar = () => {
      if (document.visibilityState === 'visible') recarregar()
    }
    document.addEventListener('visibilitychange', aoVoltar)
    return () => document.removeEventListener('visibilitychange', aoVoltar)
  }, [recarregar])

  const valida = resposta?.de === carregar ? resposta : null
  return { dados: valida?.dados, erro: valida?.erro, carregando: !valida, recarregar }
}
