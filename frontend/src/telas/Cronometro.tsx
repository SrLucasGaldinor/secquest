import { useEffect, useState } from 'react'
import { CATS } from '../arte'
import { Carregando, Erro } from '../componentes/Erro'
import { ProgressoDaSessao } from '../componentes/ProgressoDaSessao'
import { guardarCronometro, segundosDecorridos } from '../componentes/cronometro'
import { useApp } from '../contexto'
import { fmtMin, progEff, relogio } from '../formato'
import { salvarSessao } from '../salvarSessao'
import { usePrevia } from '../usePrevia'
import { Barra } from '../componentes/Barra'
import { Ladrilho } from '../componentes/Ladrilho'

const LIMITE_MINUTOS = 600

export function Cronometro() {
  const { estado, mudar, atividades, recarregar, ir, cronometro, mudarCronometro } = useApp()
  const [agora, setAgora] = useState(() => Date.now())
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)
  const rodando = cronometro !== null && cronometro.inicio !== null

  useEffect(() => {
    if (!rodando) return
    const id = window.setInterval(() => setAgora(Date.now()), 1000)
    return () => window.clearInterval(id)
  }, [rodando])

  const atividade = atividades.find((a) => a.id === cronometro?.atividadeId)
  const decorridos = cronometro ? Math.floor(segundosDecorridos(cronometro, agora) / 60) : 0
  const escolhaDaPrevia = estado.prog && estado.prog.atividadeId === atividade?.id ? estado.prog : null
  // As páginas contam para a missão de leitura, por isso entram na prévia dos circuitos.
  const paginas = atividade?.categoria === 'LEITURA' ? progEff(atividade, escolhaDaPrevia).delta : 0
  const previa = usePrevia(atividade?.categoria ?? null, Math.min(decorridos, LIMITE_MINUTOS), paginas)
  if (!cronometro) return <Carregando />

  function descartar() {
    guardarCronometro(null)
    mudarCronometro(null)
    mudar({ prog: null, confirmaDescarte: false })
    ir('registrar')
  }

  if (!atividade) {
    return (
      <div className="col g16">
        <Erro mensagem="Não encontrei a atividade deste cronômetro. Ela pode ter sido concluída." />
        <button type="button" className="btn btn--sec" onClick={descartar}>
          Descartar sessão
        </button>
      </div>
    )
  }

  const segundos = segundosDecorridos(cronometro, agora)
  const minutos = Math.floor(segundos / 60)
  const cat = CATS.find((c) => c.api === atividade.categoria) ?? CATS[0]
  const escolha = estado.prog && estado.prog.atividadeId === atividade.id ? estado.prog : null

  function alternar() {
    if (!cronometro) return
    const instante = Date.now()
    setAgora(instante)
    const novo =
      cronometro.inicio !== null
        ? { ...cronometro, acumulado: cronometro.acumulado + Math.max(0, instante - cronometro.inicio), inicio: null }
        : { ...cronometro, inicio: instante }
    guardarCronometro(novo)
    mudarCronometro(novo)
    mudar({ confirmaDescarte: false })
  }

  async function concluir() {
    if (!atividade || minutos < 1 || salvando) return
    if (minutos > LIMITE_MINUTOS) {
      setErro(
        `O cronômetro marca ${fmtMin(minutos)} e o limite por registro é de ${LIMITE_MINUTOS} minutos. ` +
          'Nada foi salvo e o tempo continua aqui. Descarte a sessão e lance o tempo manualmente.',
      )
      return
    }
    setSalvando(true)
    setErro('')
    try {
      const flash = await salvarSessao(atividade, minutos, escolha)
      guardarCronometro(null)
      mudarCronometro(null)
      mudar({
        flash,
        cat: 'estudo',
        atividadeId: null,
        novoNome: '',
        novoTotal: '',
        minutos: '30',
        prog: null,
        confirmaDescarte: false,
      })
      recarregar()
      ir('missoes')
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Não foi possível salvar.')
    } finally {
      setSalvando(false)
    }
  }

  function aoDescartar() {
    if (minutos >= 1 && !estado.confirmaDescarte) {
      mudar({ confirmaDescarte: true })
      return
    }
    descartar()
  }

  return (
    <div className="col g16">
      <div className="linha-rec">
        <div className={rodando ? 'rec-tag' : 'rec-tag rec-tag--pausa'}>{rodando ? '[ REC ]' : '[ PAUSA ]'}</div>
        <div className="sessao-estado">sessão em andamento</div>
      </div>

      <div className={`painel sessao-cartao cat-${cat.id}`}>
        <Ladrilho categoria={atividade.categoria} tamanho={48} />
        <div className="col g2 sessao-meio">
          <div className="rotulo rotulo--leve">{cat.rotulo}</div>
          <div className="sessao-nome">{atividade.nome}</div>
        </div>
      </div>

      <div className="painel relogio-cartao">
        <div className={rodando ? 'relogio' : 'relogio relogio--pausa'}>{relogio(segundos)}</div>
        <div className="rotulo rotulo--leve">tempo decorrido</div>
      </div>

      <div className="painel col g12">
        <div className="rotulo--linha rotulo">
          <span>XP ao concluir</span>
          <span className="xp-valor">+{minutos < 1 ? 0 : (previa?.xp ?? minutos)} XP</span>
        </div>
        <Barra pct={Math.round((100 * (segundos % 60)) / 60)} altura={10} cor="verde" listras />
        <div className="legenda">
          {rodando ? '' : 'em pausa · '}próximo XP em {60 - (segundos % 60)} s
        </div>
        {previa && previa.circuitos > 0 && (
          <div className="legenda legenda--ciano">+{previa.circuitos} circuitos: fecha as 3 missões de hoje</div>
        )}
      </div>

      <ProgressoDaSessao atividade={atividade} />

      <div className="col g10">
        <button type="button" className="btn btn--primario" disabled={minutos < 1 || salvando} onClick={concluir}>
          Concluir e salvar
        </button>
        <div className="legenda">
          {minutos < 1
            ? '> registre pelo menos 1 minuto para poder salvar'
            : `> serão salvos ${fmtMin(minutos)} em ${atividade.nome}`}
        </div>
        {erro && <Erro mensagem={erro} />}
        <button type="button" className="btn btn--sec" onClick={alternar}>
          {rodando ? 'Pausar' : 'Retomar'}
        </button>
        <button
          type="button"
          className="btn-link btn-link--descartar"
          data-confirmar={estado.confirmaDescarte}
          onClick={aoDescartar}
        >
          {estado.confirmaDescarte ? 'Toque de novo para descartar a sessão' : 'Descartar sessão'}
        </button>
      </div>
    </div>
  )
}