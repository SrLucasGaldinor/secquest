export type Saude = {
  status: 'ok' | 'falha'
  banco: 'ok' | 'falha'
  versao: string
  horaServidor: string
}

const SEM_CONEXAO =
  'Não foi possível falar com o servidor. Verifique se o backend está rodando e tente de novo.'

function ehSaude(corpo: unknown): corpo is Saude {
  return typeof corpo === 'object' && corpo !== null && 'banco' in corpo && 'horaServidor' in corpo
}

/**
 * Consulta GET /api/saude. Um 503 com corpo válido é uma resposta do backend
 * (banco em falha); qualquer outra coisa é tratada como erro de conexão.
 */
export async function buscarSaude(): Promise<Saude> {
  try {
    const resposta = await fetch('/api/saude', {
      cache: 'no-store',
      signal: AbortSignal.timeout(8000),
    })
    const corpo: unknown = await resposta.json()
    if (ehSaude(corpo)) {
      return corpo
    }
  } catch {
    // Rede fora, tempo esgotado ou resposta que não é JSON (erro do proxy).
  }
  throw new Error(SEM_CONEXAO)
}
