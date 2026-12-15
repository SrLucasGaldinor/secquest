import { useState } from 'react'
import { listarAtividadesAtivas } from '../api/atividades'
import { usarBloqueio } from '../api/descansos'
import { registrosDoDia } from '../api/registros'
import { buscarResumo, type Resumo } from '../api/resumo'
import { Carregando, Cartao, Erro, Vazio } from '../componentes/comuns'
import { NivelXp } from '../componentes/NivelXp'
import { ProgressoAtividade } from '../componentes/ProgressoAtividade'
import { dataCurta, detalheDoRegistro, dias } from '../formato'
import { useDados } from '../useDados'

async function carregarHoje() {
  const resumo = await buscarResumo()
  const [registros, atividades] = await Promise.all([
    registrosDoDia(resumo.hoje),
    listarAtividadesAtivas(),
  ])
  return { resumo, registros, atividades }
}

function situacao({ ofensiva }: Resumo): string {
  if (ofensiva.registrouHoje) return 'Ofensiva garantida hoje.'
  if (ofensiva.descansoHoje) return 'Dia de descanso: a ofensiva está protegida.'
  if (ofensiva.atual > 0) return 'Ofensiva em risco: registre algo hoje.'
  return 'Registre uma sessão para começar a ofensiva.'
}

export function Hoje() {
  const { dados, erro, carregando, recarregar } = useDados(carregarHoje)
  const [erroNoBloqueio, setErroNoBloqueio] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (carregando) return <Carregando />
  if (!dados) return <Erro mensagem={erro ?? ''} tentar={recarregar} />
  const { resumo, registros, atividades } = dados

  async function bloquear() {
    setErroNoBloqueio('')
    setEnviando(true)
    try {
      await usarBloqueio()
    } catch (e) {
      setErroNoBloqueio((e as Error).message)
    }
    recarregar()
    setEnviando(false)
  }

  return (
    <>
      <p className="suave mono">{dataCurta(resumo.hoje)}</p>

      <Cartao titulo="Herói">
        <NivelXp resumo={resumo} />
      </Cartao>

      <Cartao titulo="Ofensiva">
        <p className="destaque grande">{dias(resumo.ofensiva.atual)}</p>
        <p>{situacao(resumo)}</p>
        <button
          type="button"
          onClick={bloquear}
          disabled={!resumo.ofensiva.podeUsarBloqueio || enviando}
        >
          Usar bloqueio semanal
        </button>
        <p className="suave">
          {resumo.ofensiva.bloqueioDisponivel
            ? '1 bloqueio disponível nesta semana.'
            : 'Bloqueio desta semana já usado. Renova na segunda.'}
        </p>
        {erroNoBloqueio && <Erro mensagem={erroNoBloqueio} />}
      </Cartao>

      <Cartao titulo="Registros de hoje">
        {registros.length === 0 && <Vazio>Nada registrado hoje.</Vazio>}
        <ul className="lista">
          {registros.map((r) => (
            <li key={r.id}>
              <strong>{r.atividadeNome}</strong>
              <span className="suave">{detalheDoRegistro(r)}</span>
              {r.nota && <span>{r.nota}</span>}
            </li>
          ))}
        </ul>
        <a className="botao principal" href="#registrar">
          Registrar sessão
        </a>
      </Cartao>

      <Cartao titulo="Atividades em andamento">
        {atividades.length === 0 && <Vazio>Nenhuma atividade em andamento.</Vazio>}
        {atividades.map((a) => (
          <ProgressoAtividade key={a.id} atividade={a} />
        ))}
      </Cartao>
    </>
  )
}
