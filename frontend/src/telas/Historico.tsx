import { useCallback, useState, type FormEvent } from 'react'
import { descansosDoMes } from '../api/descansos'
import { editarRegistro, registrosDoMes, type Registro } from '../api/registros'
import { buscarResumo } from '../api/resumo'
import { Carregando, Cartao, Erro, Vazio } from '../componentes/comuns'
import { dataCurta, detalheDoRegistro, nomeDoMes } from '../formato'
import { useDados } from '../useDados'

const DIAS_DA_SEMANA = ['seg', 'ter', 'qua', 'qui', 'sex', 'sáb', 'dom']

// Contas de calendário (só desenho da grade), em UTC para não depender do fuso do aparelho.
function mesVizinho(mes: string, passo: number): string {
  const [ano, m] = mes.split('-').map(Number)
  return new Date(Date.UTC(ano, m - 1 + passo, 1)).toISOString().slice(0, 7)
}

function grade(mes: string) {
  const [ano, m] = mes.split('-').map(Number)
  const vazios = (new Date(Date.UTC(ano, m - 1, 1)).getUTCDay() + 6) % 7
  const quantidade = new Date(Date.UTC(ano, m, 0)).getUTCDate()
  const datas = Array.from({ length: quantidade }, (_, i) => `${mes}-${String(i + 1).padStart(2, '0')}`)
  return { vazios, datas }
}

function ItemRegistro({ registro, aoSalvar }: { registro: Registro; aoSalvar: () => void }) {
  const [editando, setEditando] = useState(false)
  const [minutos, setMinutos] = useState('')
  const [nota, setNota] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  function abrir() {
    setMinutos(String(registro.minutos))
    setNota(registro.nota ?? '')
    setErro('')
    setEditando(true)
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      // Campo vazio de minutos vira 0, para o servidor recusar em vez de ignorar.
      await editarRegistro(registro.id, { minutos: Number(minutos), nota })
      setEditando(false)
      aoSalvar()
    } catch (e) {
      setErro((e as Error).message)
    }
    setEnviando(false)
  }

  return (
    <li>
      <strong>{registro.atividadeNome}</strong>
      <span className="suave">{detalheDoRegistro(registro)}</span>
      {!editando && registro.nota && <span>{registro.nota}</span>}
      {editando ? (
        <form className="formulario" onSubmit={salvar} noValidate>
          <label>
            Minutos
            <input
              type="number"
              inputMode="numeric"
              value={minutos}
              onChange={(e) => setMinutos(e.target.value)}
            />
          </label>
          <label>
            Nota
            <input value={nota} maxLength={200} onChange={(e) => setNota(e.target.value)} />
          </label>
          {erro && <Erro mensagem={erro} />}
          <div className="botoes">
            <button type="submit" className="principal" disabled={enviando}>
              Salvar
            </button>
            <button type="button" onClick={() => setEditando(false)}>
              Cancelar
            </button>
          </div>
        </form>
      ) : (
        <button type="button" className="discreto" onClick={abrir}>
          Editar
        </button>
      )}
    </li>
  )
}

function Calendario({ hoje }: { hoje: string }) {
  const [mes, setMes] = useState(hoje.slice(0, 7))
  const [dia, setDia] = useState<string | null>(hoje)
  const carregar = useCallback(
    () => Promise.all([registrosDoMes(mes), descansosDoMes(mes)]),
    [mes],
  )
  const { dados, erro, carregando, recarregar } = useDados(carregar)

  const registros = dados?.[0] ?? []
  const comRegistro = new Set(registros.map((r) => r.data))
  const comDescanso = new Set(dados?.[1] ?? [])
  const doDia = registros.filter((r) => r.data === dia)
  const { vazios, datas } = grade(mes)

  function irPara(novo: string) {
    setMes(novo)
    setDia(null)
  }

  return (
    <>
      <Cartao titulo="Calendário">
        <div className="linha">
          <button type="button" aria-label="Mês anterior" onClick={() => irPara(mesVizinho(mes, -1))}>
            ‹
          </button>
          <strong className="mono">{nomeDoMes(mes)}</strong>
          <button
            type="button"
            aria-label="Próximo mês"
            disabled={mes >= hoje.slice(0, 7)}
            onClick={() => irPara(mesVizinho(mes, 1))}
          >
            ›
          </button>
        </div>

        <div className="calendario">
          {DIAS_DA_SEMANA.map((d) => (
            <span key={d} className="suave mono">
              {d}
            </span>
          ))}
          {Array.from({ length: vazios }, (_, i) => (
            <span key={`vazio-${i}`} />
          ))}
          {datas.map((data) => {
            const registro = comRegistro.has(data)
            const descanso = !registro && comDescanso.has(data)
            const marca = registro ? 'com registro' : descanso ? 'descanso' : ''
            return (
              <button
                key={data}
                type="button"
                className={[
                  registro && 'registro',
                  descanso && 'descanso',
                  data === hoje && 'hoje',
                ]
                  .filter(Boolean)
                  .join(' ')}
                aria-pressed={data === dia}
                aria-label={`${dataCurta(data)}${marca && `, ${marca}`}`}
                onClick={() => setDia(data)}
              >
                {Number(data.slice(8))}
              </button>
            )
          })}
        </div>
        <p className="suave legenda">
          <span className="amostra registro" /> registro
          <span className="amostra descanso" /> descanso
        </p>
      </Cartao>

      <Cartao titulo={dia ? `Registros de ${dataCurta(dia)}` : 'Registros do dia'}>
        {carregando && <Carregando />}
        {erro && <Erro mensagem={erro} tentar={recarregar} />}
        {dados && !dia && <Vazio>Selecione um dia no calendário.</Vazio>}
        {dados && dia && doDia.length === 0 && (
          <Vazio>{comDescanso.has(dia) ? 'Dia de descanso.' : 'Nenhum registro neste dia.'}</Vazio>
        )}
        <ul className="lista">
          {doDia.map((r) => (
            <ItemRegistro key={r.id} registro={r} aoSalvar={recarregar} />
          ))}
        </ul>
      </Cartao>
    </>
  )
}

export function Historico() {
  const { dados, erro, carregando, recarregar } = useDados(buscarResumo)
  if (carregando) return <Carregando />
  if (!dados) return <Erro mensagem={erro ?? ''} tentar={recarregar} />
  return <Calendario hoje={dados.hoje} />
}
