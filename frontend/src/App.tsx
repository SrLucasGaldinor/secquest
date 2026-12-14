import { useCallback, useEffect, useState } from 'react'
import { buscarSaude, type Saude } from './api/saude'

type Estado =
  | { fase: 'carregando' }
  | { fase: 'pronto'; saude: Saude }
  | { fase: 'erro'; mensagem: string }

const formatadorHora = new Intl.DateTimeFormat('pt-BR', {
  timeZone: 'America/Sao_Paulo',
  dateStyle: 'short',
  timeStyle: 'medium',
})

function consultar(): Promise<Estado> {
  return buscarSaude().then(
    (saude): Estado => ({ fase: 'pronto', saude }),
    (erro: Error): Estado => ({ fase: 'erro', mensagem: erro.message }),
  )
}

export default function App() {
  const [estado, setEstado] = useState<Estado>({ fase: 'carregando' })

  const atualizar = useCallback(() => {
    setEstado({ fase: 'carregando' })
    void consultar().then(setEstado)
  }, [])

  useEffect(() => {
    void consultar().then(setEstado)
  }, [])

  const carregando = estado.fase === 'carregando'
  const saude = estado.fase === 'pronto' ? estado.saude : null

  let backend = { texto: 'verificando…', classe: '' }
  if (saude) backend = { texto: 'online', classe: 'ok' }
  if (estado.fase === 'erro') backend = { texto: 'sem resposta', classe: 'falha' }

  return (
    <main className="tela">
      <h1>
        SecQuest<span aria-hidden="true">_</span>
      </h1>

      <section className="cartao" aria-labelledby="titulo-status" aria-busy={carregando}>
        <h2 id="titulo-status">Status do servidor</h2>

        <dl aria-live="polite">
          <div>
            <dt>Backend</dt>
            <dd className={backend.classe}>{backend.texto}</dd>
          </div>
          <div>
            <dt>Banco</dt>
            <dd className={saude?.banco ?? ''}>{saude?.banco ?? '—'}</dd>
          </div>
          <div>
            <dt>Hora do servidor</dt>
            <dd>{saude ? formatadorHora.format(new Date(saude.horaServidor)) : '—'}</dd>
          </div>
        </dl>

        {estado.fase === 'erro' && (
          <p className="erro" role="alert">
            {estado.mensagem}
          </p>
        )}

        <button type="button" onClick={atualizar} disabled={carregando}>
          Atualizar
        </button>
      </section>
    </main>
  )
}
