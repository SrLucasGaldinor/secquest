import { useCallback, useState } from 'react'
import { descansosDoMes } from '../api/descansos'
import { editarRegistro, registrosDoMes, type Registro } from '../api/registros'
import { catPorApi } from '../arte'
import { Erro } from '../componentes/Erro'
import { Concluida, SetaDireita, SetaEsquerda } from '../componentes/Icones'
import { Ladrilho } from '../componentes/Ladrilho'
import { useApp } from '../contexto'
import {
  dateLabel,
  diaAnterior,
  fmtMin,
  MESES_COMPLETOS,
  pad,
  textoDaSessao,
  tituloDoMes,
} from '../formato'
import { useDados } from '../useDados'

const CABECA = ['S', 'T', 'Q', 'Q', 'S', 'S', 'D']

/** Painel de edição da sessão: minutos e nota. Fica escondido até tocar na linha. */
function EditarSessao({ registro, aoFechar, aoSalvar }: { registro: Registro; aoFechar: () => void; aoSalvar: () => void }) {
  const [minutos, setMinutos] = useState(String(registro.minutos))
  const [nota, setNota] = useState(registro.nota ?? '')
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)
  const n = parseInt(minutos, 10)
  const valido = n > 0 && n <= 600

  async function salvar() {
    if (!valido || salvando) return
    setSalvando(true)
    try {
      await editarRegistro(registro.id, { minutos: n, nota })
      aoSalvar()
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Não foi possível salvar.')
    } finally {
      setSalvando(false)
    }
  }

  return (
    <div className="edicao-sessao">
      <div className="rotulo">
        <span className="marca-verde">//</span> editar sessão
      </div>
      <div className="linha-campo">
        <label htmlFor={`min-${registro.id}`}>Minutos</label>
        <input
          id={`min-${registro.id}`}
          className="campo-num w96"
          type="number"
          min={1}
          max={600}
          value={minutos}
          onChange={(e) => setMinutos(e.target.value)}
        />
      </div>
      <input
        className="campo"
        type="text"
        maxLength={200}
        placeholder="Nota da sessão (opcional)"
        aria-label="Nota da sessão"
        value={nota}
        onChange={(e) => setNota(e.target.value)}
      />
      {erro && <Erro mensagem={erro} />}
      <div className="edicao-botoes">
        <button type="button" className="btn btn--primario" disabled={!valido || salvando} onClick={salvar}>
          Salvar
        </button>
        <button type="button" className="btn btn--sec" onClick={aoFechar}>
          Cancelar
        </button>
      </div>
    </div>
  )
}

export function Logs() {
  const { estado, mudar, resumo, atividades, recarregar, ir } = useApp()
  const [editando, setEditando] = useState<number | null>(null)
  const hoje = resumo.hoje
  const ontem = diaAnterior(hoje)

  const [ah, mh] = hoje.split('-').map(Number)
  const agoraIdx = ah * 12 + (mh - 1)
  const primeiro = resumo.totais.primeiroDia
  const minIdx = primeiro ? Math.min(agoraIdx, Number(primeiro.slice(0, 4)) * 12 + Number(primeiro.slice(5, 7)) - 1) : agoraIdx
  const viewIdx = Math.max(minIdx, agoraIdx + Math.min(0, estado.calOff))
  const ano = Math.floor(viewIdx / 12)
  const mes = viewIdx % 12
  const mesChave = `${ano}-${pad(mes + 1)}`
  const podeVoltar = viewIdx > minIdx
  const podeAvancar = viewIdx < agoraIdx

  const carregar = useCallback(
    () => Promise.all([registrosDoMes(mesChave), descansosDoMes(mesChave)]),
    // O resumo muda quando algo é registrado ou o bloqueio é usado: busca o mês de novo.
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [mesChave, resumo.xpTotal, resumo.ofensiva.descansoHoje],
  )
  const { dados, erro, carregando, recarregar: recarregarMes } = useDados(carregar)
  const registros = dados ? dados[0] : []
  const descansos = new Set(dados ? dados[1] : [])
  const comRegistro = new Set(registros.map((r) => r.data))

  const lead = (new Date(ano, mes, 1).getDay() + 6) % 7
  const diasNoMes = new Date(ano, mes + 1, 0).getDate()
  const celulas: (number | null)[] = [...Array<null>(lead).fill(null), ...Array.from({ length: diasNoMes }, (_, i) => i + 1)]

  const visiveis = estado.selDia ? registros.filter((r) => r.data === estado.selDia) : registros
  const grupos: { data: string; itens: Registro[]; soma: number }[] = []
  for (const r of visiveis) {
    const ultimo = grupos[grupos.length - 1]
    if (ultimo && ultimo.data === r.data) {
      ultimo.itens.push(r)
      ultimo.soma += r.minutos
    } else {
      grupos.push({ data: r.data, itens: [r], soma: r.minutos })
    }
  }

  const rotuloDoDia = estado.selDia ? dateLabel(estado.selDia, hoje, ontem).toLowerCase() : ''
  const vazio = estado.selDia
    ? descansos.has(estado.selDia) && !comRegistro.has(estado.selDia)
      ? `> ${rotuloDoDia}: dia de descanso (bloqueio semanal).`
      : `> nenhum registro ${rotuloDoDia === 'hoje' || rotuloDoDia === 'ontem' ? '' : 'em '}${rotuloDoDia}.`
    : `> nenhum registro em ${MESES_COMPLETOS[mes]} de ${ano}.`
  const melhor = resumo.ofensiva.melhor
  const concluidas = atividades.filter((a) => a.concluida).length

  return (
    <div className="col g16">
      <div className="painel calendario">
        <div className="cal-cabeca">
          <button
            type="button"
            className="btn-icone"
            aria-label="Mês anterior"
            disabled={!podeVoltar}
            onClick={() => mudar({ calOff: estado.calOff - 1, selDia: null })}
          >
            <SetaEsquerda />
          </button>
          <div className="cal-titulo">{tituloDoMes(viewIdx)}</div>
          <button
            type="button"
            className="btn-icone"
            aria-label="Próximo mês"
            disabled={!podeAvancar}
            onClick={() => mudar({ calOff: Math.min(0, estado.calOff + 1), selDia: null })}
          >
            <SetaDireita tamanho={20} />
          </button>
        </div>
        <div className="cal-grade">
          {CABECA.map((h, i) => (
            <div key={i} className="cal-semana">
              {h}
            </div>
          ))}
          {celulas.map((d, i) => {
            if (d === null) return <div key={`b${i}`} />
            const chave = `${ano}-${pad(mes + 1)}-${pad(d)}`
            const feito = comRegistro.has(chave)
            const descanso = !feito && descansos.has(chave)
            const futuro = chave > hoje
            const variante = feito
              ? 'cal-dia--feito'
              : descanso
                ? 'cal-dia--descanso'
                : chave === hoje
                  ? 'cal-dia--hoje'
                  : futuro
                    ? 'cal-dia--futuro'
                    : ''
            return (
              <button
                key={chave}
                type="button"
                className={`cal-dia ${variante}`}
                disabled={futuro}
                aria-pressed={estado.selDia === chave}
                aria-label={`${d} de ${MESES_COMPLETOS[mes]}${feito ? ', com registro' : descanso ? ', dia de descanso' : ''}`}
                onClick={() => mudar({ selDia: estado.selDia === chave ? null : chave })}
              >
                {d}
              </button>
            )
          })}
        </div>
        {estado.selDia && (
          <div className="cal-limpar">
            <button type="button" className="btn-contorno" onClick={() => mudar({ selDia: null })}>
              Limpar
            </button>
          </div>
        )}
      </div>

      <div className="numeros">
        <div className="painel numero">
          <div className="numero-valor">{comRegistro.size}</div>
          <div className="numero-rotulo">dias com registro no mês</div>
        </div>
        <div className="painel numero">
          <div className="numero-valor">{melhor}</div>
          <div className="numero-rotulo">{melhor === 1 ? 'dia: maior ofensiva' : 'dias: maior ofensiva'}</div>
        </div>
      </div>

      <button type="button" className="btn-concluidas" onClick={() => { mudar({ detalheId: null, flash: null, confirmaBloqueio: false }); ir('concluidas') }}>
        <span>
          <Concluida />
          <span>Ver atividades concluídas</span>
        </span>
        <span className="contagem">
          <span>{concluidas}</span>
          <SetaDireita />
        </span>
      </button>

      {erro && <Erro mensagem={erro} aoTentar={recarregarMes} />}
      {!erro && carregando && <div className="vazio vazio--14">&gt; carregando...</div>}
      {!erro && !carregando && grupos.length === 0 && <div className="vazio vazio--14">{vazio}</div>}

      {grupos.map((g) => (
        <div key={g.data} className="grupo-dia">
          <div className="rotulo grupo-topo">
            <span>
              <span className="marca-verde">//</span> {dateLabel(g.data, hoje, ontem)}
            </span>
            <span>{fmtMin(g.soma)}</span>
          </div>
          {g.itens.map((r) => {
            const cat = catPorApi(r.categoria)
            const progresso = textoDaSessao(r, { categoria: r.categoria, unidade: r.atividadeUnidade })
            const aberto = editando === r.id
            return (
              <div key={r.id} className="col g10">
                <div
                  className="linha-log"
                  role="button"
                  tabIndex={0}
                  aria-expanded={aberto}
                  onClick={() => setEditando(aberto ? null : r.id)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault()
                      setEditando(aberto ? null : r.id)
                    }
                  }}
                >
                  <Ladrilho categoria={r.categoria} tamanho={40} />
                  <div className="linha-log-texto">
                    <div className="linha-log-nome">{r.atividadeNome}</div>
                    <div className="linha-log-cat">
                      {cat.rotulo}
                      {progresso ? ` · ${progresso}` : ''}
                    </div>
                  </div>
                  <div className="linha-log-tempo">{fmtMin(r.minutos)}</div>
                </div>
                {aberto && (
                  <EditarSessao
                    registro={r}
                    aoFechar={() => setEditando(null)}
                    aoSalvar={() => {
                      setEditando(null)
                      recarregarMes()
                      recarregar()
                    }}
                  />
                )}
              </div>
            )
          })}
        </div>
      ))}
    </div>
  )
}