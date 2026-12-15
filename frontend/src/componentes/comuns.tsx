import type { ReactNode } from 'react'

export function Cartao({ titulo, children }: { titulo?: string; children: ReactNode }) {
  return (
    <section className="cartao">
      {titulo && <h2>{titulo}</h2>}
      {children}
    </section>
  )
}

export function Carregando() {
  return (
    <p className="suave" role="status">
      Carregando…
    </p>
  )
}

export function Vazio({ children }: { children: ReactNode }) {
  return <p className="suave">{children}</p>
}

export function Erro({ mensagem, tentar }: { mensagem: string; tentar?: () => void }) {
  return (
    <div className="erro" role="alert">
      <p>{mensagem}</p>
      {tentar && (
        <button type="button" onClick={tentar}>
          Tentar de novo
        </button>
      )}
    </div>
  )
}

export function Barra({ valor, maximo, rotulo }: { valor: number; maximo: number; rotulo: string }) {
  const largura = maximo > 0 ? Math.min(100, (100 * valor) / maximo) : 0
  return (
    <div
      className="barra"
      role="progressbar"
      aria-label={rotulo}
      aria-valuemin={0}
      aria-valuemax={maximo}
      aria-valuenow={Math.min(valor, maximo)}
    >
      <span style={{ width: `${largura}%` }} />
    </div>
  )
}
