const SEM_CONEXAO =
  'Não foi possível falar com o servidor. Verifique se o backend está rodando e tente de novo.'
const SEM_CONFIRMACAO =
  'O servidor não respondeu. Confira no Histórico se os dados foram salvos antes de tentar de novo.'

function mensagemDoServidor(corpo: unknown): string | null {
  if (typeof corpo === 'object' && corpo !== null && 'erro' in corpo) {
    return String(corpo.erro)
  }
  return null
}

/**
 * Chama a API. Erros de regra chegam como { "erro": "..." } e viram a mensagem da exceção.
 * Nada é guardado no aparelho para envio posterior.
 */
export async function requisitar<T>(
  caminho: string,
  metodo: 'GET' | 'POST' | 'PATCH' = 'GET',
  dados?: unknown,
): Promise<T> {
  let resposta: Response
  let corpo: unknown
  try {
    resposta = await fetch(caminho, {
      method: metodo,
      cache: 'no-store',
      headers: dados === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: dados === undefined ? undefined : JSON.stringify(dados),
      signal: AbortSignal.timeout(8000),
    })
    corpo = resposta.status === 204 ? undefined : await resposta.json()
  } catch {
    throw new Error(metodo === 'GET' ? SEM_CONEXAO : SEM_CONFIRMACAO)
  }
  if (!resposta.ok) {
    throw new Error(mensagemDoServidor(corpo) ?? SEM_CONEXAO)
  }
  return corpo as T
}
