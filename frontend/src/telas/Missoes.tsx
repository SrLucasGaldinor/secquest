import { useEffect, useState } from 'react'
import { usarBloqueio } from '../api/descansos'
import { chamaAcesa, chamaApagada, CATS, catPorApi } from '../arte'
import { ajudaDasMissoes } from '../ajudas'
import { BotaoAjuda } from '../componentes/Ajuda'
import { BadgeEquipado } from '../componentes/BadgeEquipado'
import { Anel, BarraDeXp } from '../componentes/Heroi'
import { dadosDoHeroi } from '../heroi'
import { Barra } from '../componentes/Barra'
import { Erro } from '../componentes/Erro'
import { Cadeado, Check, Chip, Lua, Play } from '../componentes/Icones'
import { Ladrilho } from '../componentes/Ladrilho'
import { useApp } from '../contexto'
import { estadoDaOfensiva, fmtMin, passouDoEstimado, plural, porcentagem, textoDaContagem, textoDoProgresso } from '../formato'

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

  // Ao passar da meia-noite do servidor, busca o resumo do novo dia.
  useEffect(() => {
    if (restante === 0) recarregar()
  }, [restante, recarregar])

  const textos = {
    ok: ['OK', 'Ofensiva garantida', `Você já registrou ${fmtMin(resumo.minutosHoje)} hoje. Amanhã a sequência continua.`],
    descanso: ['DESCANSO', 'Dia de descanso', 'Ofensiva protegida pelo bloqueio semanal.'],
    alerta: ['ALERTA', 'Sua ofensiva está em risco', textoDaContagem(restante)],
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

function MissoesDeHoje() {
  const { mudar, resumo, ir } = useApp()
  const m = resumo.missoes
  const feitas = m.itens.filter((i) => i.cumprida).length

  return (
    <div className="painel col g12">
      <div className="rotulo rotulo--linha">
        <span>
          <span className="marca-verde">//</span> missões de hoje
        </span>
        <span>{feitas}/3</span>
      </div>
      {m.itens.map((i) => {
        const cat = catPorApi(i.categoria)
        const paginas = i.tipo === 'PAGINAS'
        return (
          <button
            key={i.categoria}
            type="button"
            className={`missao cat-${cat.id}`}
            data-cumprida={i.cumprida}
            onClick={() => {
              mudar({ cat: cat.id, atividadeId: null, novoNome: '', novoTotal: '', flash: null })
              ir('registrar')
            }}
          >
            <Ladrilho categoria={i.categoria} tamanho={44} />
            <div className="missao-meio">
              <div className="col g2">
                <div className="missao-titulo">{cat.missao}</div>
                <div className="missao-linha">
                  <div className="missao-meta">{paginas ? `${i.meta} páginas` : `por ${i.meta} minutos`}</div>
                  <div className="missao-conta">
                    {i.atual}/{i.meta}
                    {paginas ? ' pgs' : ' min'}
                  </div>
                </div>
              </div>
              <Barra
                pct={Math.min(100, Math.round((100 * i.atual) / i.meta))}
                altura={6}
                cor={i.cumprida ? 'verde' : undefined}
              />
            </div>
            <div className="missao-marca">{i.cumprida && <Check />}</div>
          </button>
        )
      })}
      <div className="missao-bonus">
        <Chip />
        <span className={m.diaPerfeito ? 'missao-bonus-texto missao-bonus-texto--ok' : 'missao-bonus-texto'}>
          {m.diaPerfeito
            ? `[ OK ] +${m.circuitos} circuitos garantidos hoje`
            : `Bônus do dia: +${m.circuitos} circuitos`}
        </span>
        <BotaoAjuda ajuda={ajudaDasMissoes(m.circuitos, m.circuitosMinimo, m.circuitosMaximo)} />
      </div>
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
            <div className="rank-linha">
              <div className="rank-nome">{heroi.rank.titulo}</div>
              <BadgeEquipado largura={30} />
            </div>
          </div>
          <BarraDeXp resumo={resumo} />
          <div className="col g2">
            <div className="xp-rotulo">{heroi.xpRotulo}</div>
            <div className="xp-proximo">{heroi.xpProximo}</div>
          </div>
        </div>
      </div>

      <PainelDaOfensiva />

      <MissoesDeHoje />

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