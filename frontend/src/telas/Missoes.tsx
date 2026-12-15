import { useEffect, useState } from 'react'
import { usarBloqueio } from '../api/descansos'
import { chamaAcesa, chamaApagada, CATS } from '../arte'
import { Anel, BarraDeXp } from '../componentes/Heroi'
import { dadosDoHeroi } from '../heroi'
import { Barra } from '../componentes/Barra'
import { Erro } from '../componentes/Erro'
import { Cadeado, Check, Lua, Play } from '../componentes/Icones'
import { Ladrilho } from '../componentes/Ladrilho'
import { useApp } from '../contexto'
import { estadoDaOfensiva, fmtMin, pad, passouDoEstimado, plural, porcentagem, textoDoProgresso } from '../formato'

const DIAS = ['SEG', 'TER', 'QUA', 'QUI', 'SEX', 'SÁB', 'DOM']

function Aviso({ tag, title, detail }: { tag: string; title: string; detail: string }) {
  return (
    <div className="aviso" role="status">
      <div className="aviso-tag">[ OK ] {tag}</div>
      <div className="aviso-titulo">{title}</div>
      <div className="aviso-detalhe">{detail}</div>
    </div>
  )
}

function PainelDaOfensiva() {
  const { estado, mudar, resumo, recarregar, agora } = useApp()
  const [erro, setErro] = useState('')
  const o = resumo.ofensiva
  const situacao = estadoDaOfensiva(o)
  const restante = Math.max(0, Date.parse(resumo.fimDoDia) - agora)
  const horas = Math.floor(restante / 3600000)
  const minutos = Math.floor((restante % 3600000) / 60000)

  // Ao passar da meia-noite do servidor, busca o resumo do novo dia.
  useEffect(() => {
    if (restante === 0) recarregar()
  }, [restante, recarregar])

  const textos = {
    ok: ['OK', 'Ofensiva garantida', `Você já registrou ${fmtMin(resumo.minutosHoje)} hoje. Amanhã a sequência continua.`],
    descanso: ['DESCANSO', 'Dia de descanso', 'Ofensiva protegida pelo bloqueio semanal.'],
    alerta: ['ALERTA', 'Sua ofensiva está em risco', `Registre algo em ${horas}h ${pad(minutos)}min ou ela zera.`],
    inativa: ['INATIVA', 'Sem ofensiva ainda', 'Registre a primeira atividade de hoje para acender a chama.'],
  }[situacao]

  async function bloquear() {
    if (!estado.confirmaBloqueio) {
      mudar({ confirmaBloqueio: true })
      return
    }
    try {
      await usarBloqueio()
      setErro('')
      mudar({
        confirmaBloqueio: false,
        flash: { tag: 'BLOQUEIO USADO', title: 'Dia de descanso', detail: 'Sua ofensiva está protegida hoje.' },
      })
      recarregar()
    } catch (e) {
      mudar({ confirmaBloqueio: false })
      setErro(e instanceof Error ? e.message : 'Não foi possível usar o bloqueio.')
    }
  }

  return (
    <div className={`ofensiva ofensiva--${situacao}`}>
      <div className="ofensiva-topo">
        <img src={situacao === 'inativa' ? chamaApagada : chamaAcesa} alt="" />
        <div className="col g4">
          <div className="ofensiva-numero">{o.atual}</div>
          <div className="rotulo rotulo--leve">{o.atual === 1 ? 'dia de ofensiva' : 'dias de ofensiva'}</div>
        </div>
        <div className="ofensiva-tag">{textos[0]}</div>
      </div>
      <div className="ofensiva-titulo">{textos[1]}</div>
      <div className="ofensiva-detalhe">{textos[2]}</div>
      <div className="bloqueio">
        <div className="bloqueio-info">
          <Cadeado />
          <div className="col g2 bloqueio-meio">
            <div className="rotulo rotulo--leve">bloqueio semanal</div>
            <div className="bloqueio-valor">
              {o.bloqueioDisponivel ? '1 disponível esta semana' : 'usado · renova na segunda'}
            </div>
          </div>
        </div>
        {o.podeUsarBloqueio && (
          <button
            type="button"
            className="btn-bloqueio"
            data-confirmar={estado.confirmaBloqueio}
            onClick={bloquear}
          >
            {estado.confirmaBloqueio ? 'Confirmar' : 'Usar hoje'}
          </button>
        )}
      </div>
      {erro && <Erro mensagem={erro} />}
    </div>
  )
}

export function Missoes() {
  const { estado, mudar, resumo, atividades, ir } = useApp()
  const heroi = dadosDoHeroi(resumo)
  const dias = resumo.semana.dias
  const diasComRegistro = dias.filter((d) => d.registrou).length
  const emAndamento = atividades.filter((a) => !a.concluida)

  return (
    <div className="col g16">
      {estado.flash && <Aviso {...estado.flash} />}

      <div className="painel heroi">
        <Anel resumo={resumo} />
        <div className="col g10 heroi-meio">
          <div className="col g2">
            <div className="rotulo rotulo--leve">Rank atual</div>
            <div className="rank-nome">{heroi.rank.titulo}</div>
          </div>
          <BarraDeXp resumo={resumo} />
          <div className="col g2">
            <div className="xp-rotulo">{heroi.xpRotulo}</div>
            <div className="xp-proximo">{heroi.xpProximo}</div>
          </div>
        </div>
      </div>

      <PainelDaOfensiva />

      <div className="painel col g14">
        <div className="rotulo rotulo--linha">
          <span>
            <span className="marca-verde">//</span> esta semana
          </span>
          <span>{diasComRegistro} de 7 dias</span>
        </div>
        <div className="semana">
          {dias.map((d, i) => {
            const variante = d.registrou
              ? 'quadro--feito'
              : d.descanso
                ? 'quadro--descanso'
                : d.data === resumo.hoje
                  ? 'quadro--hoje'
                  : d.data > resumo.hoje
                    ? 'quadro--futuro'
                    : ''
            return (
              <div key={d.data} className="semana-dia">
                <div className="semana-nome">{DIAS[i]}</div>
                <div className={`quadro ${variante}`}>
                  {d.descanso && !d.registrou && <Lua />}
                  {d.registrou && <Check />}
                </div>
              </div>
            )
          })}
        </div>
        <div className="legenda">&gt; {fmtMin(resumo.semana.minutos)} registrados na semana</div>
      </div>

      <div className="painel col g20">
        <div className="rotulo rotulo--linha">
          <span>
            <span className="marca-verde">//</span> atividades
          </span>
          <span>{plural(emAndamento.length, 'atividade', 'atividades')}</span>
        </div>
        {emAndamento.length === 0 && (
          <div className="vazio">&gt; nenhuma atividade em andamento. Inicie uma para acompanhar o progresso aqui.</div>
        )}
        {CATS.map((c) => {
          const lista = emAndamento.filter((a) => a.categoria === c.api)
          if (lista.length === 0) return null
          return (
            <div key={c.id} className={`col g14 cat-${c.id}`}>
              <div className="rotulo">
                <span className="marca-cat">//</span> {c.rotulo}
              </div>
              {lista.map((a) => {
                const acima = passouDoEstimado(a)
                const direita =
                  a.categoria === 'PROJETO' ? (acima ? 'acima do estimado' : '') : fmtMin(a.minutosRegistrados)
                return (
                  <button key={a.id} type="button" className="linha-atividade" onClick={() => mudar({ detalheId: a.id })}>
                    <Ladrilho categoria={a.categoria} tamanho={40} />
                    <div className="linha-atividade-meio">
                      <div className="linha-atividade-topo">
                        <span className="nome-atividade">{a.nome}</span>
                        <span className="tempo-atividade">{textoDoProgresso(a)}</span>
                      </div>
                      <Barra pct={porcentagem(a)} cor={acima ? 'ambar' : undefined} />
                      <div className="linha-atividade-pe">
                        <span className="pe-esq">{porcentagem(a)}%</span>
                        <span className={`pe-dir ${acima ? 'pe-dir--ambar' : ''}`}>{direita}</span>
                      </div>
                    </div>
                  </button>
                )
              })}
            </div>
          )
        })}
      </div>

      <button
        type="button"
        className="btn btn--primario"
        onClick={() => {
          mudar({ atividadeId: null, novoNome: '', novoTotal: '', flash: null })
          ir('registrar')
        }}
      >
        <Play />
        <span>Iniciar atividade</span>
      </button>
    </div>
  )
}