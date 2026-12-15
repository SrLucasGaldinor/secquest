import { useCallback, useEffect, useRef, useState } from 'react'
import { detalharAtividade, editarAtividade, type Atividade, type Sessao } from '../api/atividades'
import { catPorApi } from '../arte'
import { useApp } from '../contexto'
import {
  dateLabel,
  diaAnterior,
  fmtMin,
  passouDoEstimado,
  porcentagem,
  textoDaSessao,
  unitOf,
} from '../formato'
import { useDados } from '../useDados'
import { Barra } from './Barra'
import { Carregando, Erro } from './Erro'
import { Fechar } from './Icones'
import { Ladrilho } from './Ladrilho'

function Edicao({ atividade, aoSalvar }: { atividade: Atividade; aoSalvar: () => void }) {
  const [aberto, setAberto] = useState(false)
  const [nome, setNome] = useState(atividade.nome)
  const [total, setTotal] = useState(String(atividade.total ?? ''))
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)
  const comTotal = atividade.categoria !== 'PROJETO'
  const novoTotal = parseInt(total, 10)
  const valido = nome.trim() !== '' && (!comTotal || (novoTotal > 0 && novoTotal <= 100000))

  async function salvar() {
    if (!valido || salvando) return
    setSalvando(true)
    try {
      await editarAtividade(atividade.id, comTotal ? { nome, total: novoTotal } : { nome })
      setAberto(false)
      setErro('')
      aoSalvar()
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Não foi possível salvar.')
    } finally {
      setSalvando(false)
    }
  }

  if (!aberto) {
    return (
      <button type="button" className="btn-editar" onClick={() => setAberto(true)}>
        Editar atividade
      </button>
    )
  }
  return (
    <div className="edicao-sessao">
      <div className="rotulo">
        <span className="marca-verde">//</span> editar atividade
      </div>
      <input
        className="campo"
        type="text"
        aria-label="Nome da atividade"
        value={nome}
        onChange={(e) => setNome(e.target.value)}
      />
      {comTotal && (
        <div className="linha-campo">
          <label htmlFor="totalEditado">Total ({unitOf(atividade)})</label>
          <input
            id="totalEditado"
            className="campo-num w110"
            type="number"
            min={1}
            value={total}
            onChange={(e) => setTotal(e.target.value)}
          />
        </div>
      )}
      {erro && <Erro mensagem={erro} />}
      <div className="edicao-botoes">
        <button type="button" className="btn btn--primario" disabled={!valido || salvando} onClick={salvar}>
          Salvar
        </button>
        <button type="button" className="btn btn--sec" onClick={() => setAberto(false)}>
          Cancelar
        </button>
      </div>
    </div>
  )
}

/** Janela com o detalhe de uma atividade. Fecha pelo botão, fora da janela e com Esc. */
export function ModalAtividade({ id }: { id: number }) {
  const { estado, mudar, resumo, recarregar } = useApp()
  const carregar = useCallback(() => detalharAtividade(id), [id])
  const { dados, erro, recarregar: recarregarDetalhe } = useDados(carregar)
  const [erroAcao, setErroAcao] = useState('')
  const botao = useRef<HTMLButtonElement>(null)
  const fechar = useCallback(() => mudar({ detalheId: null }), [mudar])
  const ajudaAberta = estado.ajuda !== null

  useEffect(() => {
    botao.current?.focus()
  }, [])

  useEffect(() => {
    const aoTeclar = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && !ajudaAberta) fechar()
    }
    document.addEventListener('keydown', aoTeclar)
    return () => document.removeEventListener('keydown', aoTeclar)
  }, [fechar, ajudaAberta])

  const a = dados?.atividade
  const cat = a ? catPorApi(a.categoria) : null
  const hoje = resumo.hoje
  const ontem = diaAnterior(hoje)

  async function alternarConclusao() {
    if (!a) return
    try {
      await editarAtividade(a.id, { concluida: !a.concluida })
      setErroAcao('')
      recarregarDetalhe()
      recarregar()
    } catch (e) {
      setErroAcao(e instanceof Error ? e.message : 'Não foi possível salvar.')
    }
  }

  let corpo = <Carregando />
  if (erro) {
    corpo = <Erro mensagem={erro} aoTentar={recarregarDetalhe} />
  } else if (a && cat && dados) {
    const projeto = a.categoria === 'PROJETO'
    const tot = a.minutosRegistrados
    const est = a.estimativaMinutos ?? 0
    const pct = porcentagem(a)
    const acima = passouDoEstimado(a)
    const grande = projeto ? fmtMin(tot) : `${a.feito}/${a.total} ${unitOf(a)}`
    let sub: string
    if (projeto) {
      sub = a.concluida
        ? '[ OK ] projeto concluído'
        : est
          ? acima
            ? `passou ${fmtMin(tot - est)} do estimado de ${fmtMin(est)}`
            : `de ${fmtMin(est)} estimadas · ${pct}% · faltam ${fmtMin(est - tot)}`
          : 'sem estimativa'
    } else {
      sub = a.concluida
        ? '[ OK ] concluída'
        : `${pct}% concluído · faltam ${(a.total ?? 0) - a.feito} ${unitOf(a)}`
    }
    const ultima = a.ultimaSessao ? dateLabel(a.ultimaSessao, hoje, ontem) : '—'
    const sessoesRotulo = a.sessoes === 1 ? 'sessão' : 'sessões'
    const numeros = projeto
      ? [
          [fmtMin(tot), 'tempo total'],
          [est ? fmtMin(est) : '—', 'tempo estimado'],
          [String(a.sessoes), sessoesRotulo],
          [ultima, 'última sessão'],
        ]
      : [
          [fmtMin(tot), 'tempo total'],
          [String(a.sessoes), sessoesRotulo],
          [ultima, 'última sessão'],
          [a.sessoes ? fmtMin(Math.round(tot / a.sessoes)) : '0 min', 'média por sessão'],
        ]
    corpo = (
      <>
        <div className="col g10">
          <div className="detalhe-grande">{grande}</div>
          <Barra pct={pct} altura={12} cor={acima ? 'ambar' : undefined} />
          <div className={`detalhe-sub ${a.concluida ? 'detalhe-sub--ok' : acima ? 'detalhe-sub--ambar' : ''}`}>{sub}</div>
        </div>

        <div className="detalhe-numeros">
          {numeros.map(([valor, rotulo]) => (
            <div key={rotulo} className="detalhe-numero">
              <div className="detalhe-numero-valor">{valor}</div>
              <div className="detalhe-numero-rotulo">{rotulo}</div>
            </div>
          ))}
        </div>

        <div className="col g8">
          <div className="rotulo">
            <span className="marca-verde">//</span> sessões recentes
          </div>
          {dados.sessoesRecentes.length === 0 && (
            <div className="vazio">&gt; nenhuma sessão registrada ainda.</div>
          )}
          {dados.sessoesRecentes.map((s: Sessao) => (
            <div key={s.id} className="sessao-recente">
              <span>{dateLabel(s.data, hoje, ontem)}</span>
              <span>
                <small>{textoDaSessao(s, a)}</small>
                <b>{fmtMin(s.minutos)}</b>
              </span>
            </div>
          ))}
        </div>

        {projeto && (
          <button
            type="button"
            className={`btn ${a.concluida ? 'btn--sec' : 'btn--primario'}`}
            onClick={alternarConclusao}
          >
            {a.concluida ? 'Reabrir projeto' : 'Concluir projeto'}
          </button>
        )}
        {erroAcao && <Erro mensagem={erroAcao} />}
        <Edicao
          key={`${a.nome}-${a.total}`}
          atividade={a}
          aoSalvar={() => {
            recarregarDetalhe()
            recarregar()
          }}
        />
      </>
    )
  }

  return (
    <div className="sobreposicao" onClick={fechar}>
      <div
        className="janela"
        role="dialog"
        aria-modal="true"
        aria-label={a?.nome ?? 'Atividade'}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="janela-topo">
          {a && <Ladrilho categoria={a.categoria} tamanho={48} />}
          <div className="col g2 sessao-meio">
            <div className="rotulo rotulo--leve">{cat?.rotulo ?? ''}</div>
            <div className="sessao-nome">{a?.nome ?? ''}</div>
          </div>
          <button ref={botao} type="button" className="btn-icone" aria-label="Fechar" onClick={fechar}>
            <Fechar />
          </button>
        </div>
        <div className={`col g18 ${cat ? `cat-${cat.id}` : ''}`}>{corpo}</div>
      </div>
    </div>
  )
}

