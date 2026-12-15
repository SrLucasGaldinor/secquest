import { useEffect, useState, type FormEvent, type ReactNode } from 'react'
import { listarAtividadesAtivas, type Atividade, type Categoria } from '../api/atividades'
import { criarRegistro, type NovoRegistro } from '../api/registros'
import { buscarResumo, type Resumo } from '../api/resumo'
import { Carregando, Cartao, Erro, Vazio } from '../componentes/comuns'
import {
  guardarCronometro,
  lerCronometro,
  segundosDecorridos,
  type Cronometro,
} from '../componentes/cronometro'
import { FormAtividade } from '../componentes/FormAtividade'
import { NivelXp } from '../componentes/NivelXp'
import { CATEGORIAS, dias, duracao, relogio, textoDoProgresso } from '../formato'
import { useDados } from '../useDados'

const ATALHOS = [15, 30, 45, 60, 90, 120]
const LIMITE_MINUTOS = 600

type Campos = { unidades: string; pagina: string; concluir: boolean; nota: string }
const CAMPOS_VAZIOS: Campos = { unidades: '', pagina: '', concluir: false, nota: '' }

type Ganho = { minutos: number; antes: Resumo; depois: Resumo | null }

const numero = (texto: string) => (texto.trim() === '' ? undefined : Number(texto))

/** Monta o envio com o campo que a categoria aceita. */
function dadosDaSessao(atividade: Atividade, campos: Campos): Omit<NovoRegistro, 'atividadeId'> {
  return {
    nota: campos.nota || undefined,
    unidadesConcluidas: atividade.categoria === 'ESTUDO' ? numero(campos.unidades) : undefined,
    paginaAtual: atividade.categoria === 'LEITURA' ? numero(campos.pagina) : undefined,
    concluirAtividade: atividade.categoria === 'PROJETO' ? campos.concluir : undefined,
  }
}

function CamposDaSessao({
  atividade,
  campos,
  mudar,
}: {
  atividade: Atividade
  campos: Campos
  mudar: (novos: Partial<Campos>) => void
}) {
  return (
    <>
      {atividade.categoria === 'ESTUDO' && (
        <label>
          Unidades concluídas nesta sessão
          <input
            type="number"
            inputMode="numeric"
            placeholder="0"
            value={campos.unidades}
            onChange={(e) => mudar({ unidades: e.target.value })}
          />
        </label>
      )}
      {atividade.categoria === 'LEITURA' && (
        <label>
          Parei na página
          <input
            type="number"
            inputMode="numeric"
            placeholder={String(atividade.feito)}
            value={campos.pagina}
            onChange={(e) => mudar({ pagina: e.target.value })}
          />
        </label>
      )}
      {atividade.categoria === 'PROJETO' && (
        <label className="caixa">
          <input
            type="checkbox"
            checked={campos.concluir}
            onChange={(e) => mudar({ concluir: e.target.checked })}
          />
          Concluir projeto
        </label>
      )}
      <label>
        Nota (opcional)
        <input value={campos.nota} maxLength={200} onChange={(e) => mudar({ nota: e.target.value })} />
      </label>
    </>
  )
}

function PainelCronometro({
  atividade,
  cronometro,
  mudarCronometro,
  children,
  salvar,
  enviando,
}: {
  atividade: Atividade | undefined
  cronometro: Cronometro | null
  mudarCronometro: (c: Cronometro | null) => void
  children: ReactNode
  salvar: (minutos: number) => void
  enviando: boolean
}) {
  const [agora, setAgora] = useState(() => Date.now())
  const [finalizando, setFinalizando] = useState(false)
  const [descartando, setDescartando] = useState(false)
  const [aviso, setAviso] = useState('')
  const rodando = cronometro?.inicio != null

  // O intervalo só redesenha a tela; o tempo vem da diferença entre os instantes.
  useEffect(() => {
    if (!rodando) return
    const intervalo = setInterval(() => setAgora(Date.now()), 500)
    return () => clearInterval(intervalo)
  }, [rodando])

  const segundos = cronometro ? segundosDecorridos(cronometro, agora) : 0
  const minutos = Math.floor(segundos / 60)

  function iniciar() {
    const instante = Date.now()
    setAgora(instante)
    setAviso('')
    setFinalizando(false)
    if (cronometro) mudarCronometro({ ...cronometro, inicio: instante })
    else if (atividade) mudarCronometro({ atividadeId: atividade.id, inicio: instante, acumulado: 0 })
  }

  function pausar() {
    if (!cronometro || cronometro.inicio === null) return
    const instante = Date.now()
    setAgora(instante)
    mudarCronometro({
      ...cronometro,
      inicio: null,
      acumulado: cronometro.acumulado + Math.max(0, instante - cronometro.inicio),
    })
  }

  function finalizar() {
    if (!cronometro) return
    const total = Math.floor(segundosDecorridos(cronometro, Date.now()) / 60)
    if (total < 1) {
      setAviso('Ainda não passou 1 minuto, então não há o que salvar.')
      return
    }
    pausar()
    if (total > LIMITE_MINUTOS) {
      setAviso(
        `O cronômetro marca ${duracao(total)} e o limite por registro é de ${LIMITE_MINUTOS} minutos. ` +
          'Nada foi salvo e o tempo continua aqui. Lance pelo modo manual e depois descarte o cronômetro.',
      )
      return
    }
    setAviso('')
    setFinalizando(true)
  }

  return (
    <div className="formulario">
      <p className="cronometro" role="timer">
        {relogio(segundos)}
      </p>
      <p className="suave centro mono">
        {rodando ? `próximo XP em ${60 - (segundos % 60)} s` : cronometro ? 'pausado' : 'parado'}
      </p>

      {!cronometro && (
        <button type="button" className="principal" onClick={iniciar} disabled={!atividade}>
          Iniciar
        </button>
      )}
      {cronometro && !finalizando && (
        <div className="botoes">
          <button type="button" onClick={rodando ? pausar : iniciar}>
            {rodando ? 'Pausar' : 'Retomar'}
          </button>
          <button type="button" className="principal" onClick={finalizar} disabled={!atividade}>
            Finalizar
          </button>
        </div>
      )}

      {aviso && <Erro mensagem={aviso} />}

      {finalizando && atividade && (
        <>
          {children}
          <div className="botoes">
            <button
              type="button"
              className="principal"
              onClick={() => salvar(minutos)}
              disabled={enviando}
            >
              Salvar {minutos} min
            </button>
            <button type="button" onClick={() => setFinalizando(false)}>
              Voltar
            </button>
          </div>
        </>
      )}

      {cronometro &&
        (descartando ? (
          <div className="botoes">
            <button
              type="button"
              className="alerta"
              onClick={() => {
                mudarCronometro(null)
                setDescartando(false)
                setFinalizando(false)
                setAviso('')
              }}
            >
              Confirmar descarte
            </button>
            <button type="button" onClick={() => setDescartando(false)}>
              Manter
            </button>
          </div>
        ) : (
          <button type="button" className="discreto" onClick={() => setDescartando(true)}>
            Descartar cronômetro
          </button>
        ))}
    </div>
  )
}

function ResultadoSalvo({ ganho, outra }: { ganho: Ganho; outra: () => void }) {
  const { antes, depois, minutos } = ganho
  return (
    <Cartao titulo="Registro salvo">
      {depois ? (
        <div role="status" className="formulario">
          <p className="destaque grande">+{depois.xpTotal - antes.xpTotal} XP</p>
          {depois.nivel > antes.nivel && (
            <p className="destaque">
              Subiu do nível {antes.nivel} para o nível {depois.nivel}.
            </p>
          )}
          {depois.rank.indice !== antes.rank.indice && (
            <p className="destaque">Novo título: {depois.rank.titulo}.</p>
          )}
          <NivelXp resumo={depois} />
          <p className="suave">Ofensiva: {dias(depois.ofensiva.atual)}.</p>
        </div>
      ) : (
        <p role="status">
          Sessão de {duracao(minutos)} salva. Não foi possível atualizar o XP na tela agora.
        </p>
      )}
      <div className="botoes">
        <button type="button" className="principal" onClick={outra}>
          Registrar outra
        </button>
        <a className="botao" href="#hoje">
          Ir para Hoje
        </a>
      </div>
    </Cartao>
  )
}

export function Registrar() {
  const { dados: atividades, erro, carregando, recarregar } = useDados(listarAtividadesAtivas)
  const [cronometro, setCronometro] = useState(lerCronometro)
  const [modo, setModo] = useState<'manual' | 'cronometro'>(cronometro ? 'cronometro' : 'manual')
  const [escolhida, setEscolhida] = useState<number | null>(null)
  const [criando, setCriando] = useState(false)
  const [minutos, setMinutos] = useState('')
  const [campos, setCampos] = useState(CAMPOS_VAZIOS)
  const [erroAoSalvar, setErroAoSalvar] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [ganho, setGanho] = useState<Ganho | null>(null)

  // Com o cronômetro em andamento, a atividade é a dele.
  const emUso = modo === 'cronometro' && cronometro !== null
  const idSelecionado = emUso ? cronometro.atividadeId : escolhida
  const atividade = atividades?.find((a) => a.id === idSelecionado)

  function mudarCronometro(novo: Cronometro | null) {
    if (!novo && cronometro) setEscolhida(cronometro.atividadeId)
    guardarCronometro(novo)
    setCronometro(novo)
  }

  async function salvar(alvo: Atividade, total: number | undefined, doCronometro: boolean) {
    setErroAoSalvar('')
    setEnviando(true)
    try {
      const antes = await buscarResumo()
      const registro = await criarRegistro({
        atividadeId: alvo.id,
        minutos: total,
        ...dadosDaSessao(alvo, campos),
      })
      // Já está salvo: uma falha daqui em diante não pode levar a um envio repetido.
      if (doCronometro) mudarCronometro(null)
      setMinutos('')
      setCampos(CAMPOS_VAZIOS)
      const depois = await buscarResumo().catch(() => null)
      setGanho({ minutos: registro.minutos, antes, depois })
      recarregar()
    } catch (e) {
      setErroAoSalvar((e as Error).message)
    } finally {
      setEnviando(false)
    }
  }

  function enviarManual(evento: FormEvent) {
    evento.preventDefault()
    if (atividade) void salvar(atividade, numero(minutos), false)
  }

  if (ganho) return <ResultadoSalvo ganho={ganho} outra={() => setGanho(null)} />
  if (carregando) return <Carregando />
  if (!atividades) return <Erro mensagem={erro ?? ''} tentar={recarregar} />

  const sessao = atividade && (
    <CamposDaSessao
      atividade={atividade}
      campos={campos}
      mudar={(novos) => setCampos((atual) => ({ ...atual, ...novos }))}
    />
  )

  return (
    <>
      <Cartao titulo="Atividade">
        {criando ? (
          <FormAtividade
            aoCancelar={() => setCriando(false)}
            aoCriar={(nova) => {
              setCriando(false)
              setEscolhida(nova.id)
              setCampos(CAMPOS_VAZIOS)
              recarregar()
            }}
          />
        ) : (
          <>
            {atividades.length === 0 && <Vazio>Nenhuma atividade em andamento. Crie a primeira.</Vazio>}
            {atividades.length > 0 && (
              <label>
                Escolha a atividade
                <select
                  value={atividade?.id ?? ''}
                  disabled={emUso}
                  onChange={(e) => {
                    setEscolhida(Number(e.target.value) || null)
                    setCampos(CAMPOS_VAZIOS)
                    setErroAoSalvar('')
                  }}
                >
                  <option value="">Selecione…</option>
                  {(Object.keys(CATEGORIAS) as Categoria[]).map((categoria) => (
                    <optgroup key={categoria} label={CATEGORIAS[categoria]}>
                      {atividades
                        .filter((a) => a.categoria === categoria)
                        .map((a) => (
                          <option key={a.id} value={a.id}>
                            {a.nome}
                          </option>
                        ))}
                    </optgroup>
                  ))}
                </select>
              </label>
            )}
            {atividade && <p className="suave mono">{textoDoProgresso(atividade)}</p>}
            {!emUso && (
              <button type="button" onClick={() => setCriando(true)}>
                Nova atividade
              </button>
            )}
          </>
        )}
      </Cartao>

      <Cartao titulo="Sessão">
        <div className="botoes" role="group" aria-label="Forma de registrar">
          <button type="button" aria-pressed={modo === 'manual'} onClick={() => setModo('manual')}>
            Manual
          </button>
          <button
            type="button"
            aria-pressed={modo === 'cronometro'}
            onClick={() => setModo('cronometro')}
          >
            Cronômetro
          </button>
        </div>

        {modo === 'manual' ? (
          <form className="formulario" onSubmit={enviarManual} noValidate>
            {!atividade && <Vazio>Escolha uma atividade para registrar.</Vazio>}
            <label>
              Minutos (1 a {LIMITE_MINUTOS})
              <input
                type="number"
                inputMode="numeric"
                value={minutos}
                onChange={(e) => setMinutos(e.target.value)}
              />
            </label>
            <div className="atalhos">
              {ATALHOS.map((atalho) => (
                <button
                  key={atalho}
                  type="button"
                  aria-pressed={minutos === String(atalho)}
                  onClick={() => setMinutos(String(atalho))}
                >
                  {atalho}
                </button>
              ))}
            </div>
            {sessao}
            <button type="submit" className="principal" disabled={!atividade || enviando}>
              Salvar registro
            </button>
          </form>
        ) : (
          <>
            {!atividade && !cronometro && <Vazio>Escolha uma atividade para cronometrar.</Vazio>}
            {!atividade && cronometro && (
              <Erro mensagem="A atividade deste cronômetro não está mais em andamento. Descarte o cronômetro." />
            )}
            <PainelCronometro
              atividade={atividade}
              cronometro={cronometro}
              mudarCronometro={mudarCronometro}
              salvar={(total) => atividade && void salvar(atividade, total, true)}
              enviando={enviando}
            >
              {sessao}
            </PainelCronometro>
          </>
        )}

        {erroAoSalvar && <Erro mensagem={erroAoSalvar} />}
      </Cartao>
    </>
  )
}
