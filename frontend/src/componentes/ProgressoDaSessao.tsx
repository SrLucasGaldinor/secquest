import type { Atividade } from '../api/atividades'
import { useApp } from '../contexto'
import { progEff, unitOf } from '../formato'

/** Quanto da atividade esta sessão avança. Estudo: salas ou aulas; Leitura: a página em que parou. */
export function ProgressoDaSessao({ atividade }: { atividade: Atividade }) {
  const { estado, mudar } = useApp()
  if (atividade.categoria === 'PROJETO') return null

  const escolha = estado.prog && estado.prog.atividadeId === atividade.id ? estado.prog : null
  const eff = progEff(atividade, escolha)
  const total = atividade.total ?? 0
  const restante = atividade.categoria === 'ESTUDO' ? total - atividade.feito : 0
  const definir = (parte: { units?: number; page?: string | null }) =>
    mudar({ prog: { atividadeId: atividade.id, units: 0, page: null, ...(escolha ?? {}), ...parte } })

  const titulo =
    atividade.categoria === 'ESTUDO'
      ? `${atividade.unidade === 'AULAS' ? 'Aulas' : 'Salas'} concluídas nesta sessão`
      : 'Parei na página'
  const legenda =
    atividade.categoria === 'ESTUDO'
      ? `> ${eff.done}/${total} ${unitOf(atividade)}${eff.finishNow ? ' · conclui a atividade ao salvar' : ` · faltam ${total - eff.done}`}`
      : `> ${eff.done}/${total} Pgs${eff.delta > 0 ? ` · +${eff.delta} nesta sessão` : ''}${eff.finishNow ? ' · conclui o livro ao salvar' : ''}`

  return (
    <div className="painel col g12">
      <div className="rotulo">
        <span className="marca-verde">//</span> {titulo}
      </div>
      {atividade.categoria === 'ESTUDO' ? (
        <div className="centro">
          <button
            type="button"
            className="passo"
            aria-label="Menos um"
            disabled={eff.delta <= 0}
            onClick={() => definir({ units: Math.max(0, eff.delta - 1) })}
          >
            &minus;
          </button>
          <div className="progresso-sessao-valor">{eff.delta}</div>
          <button
            type="button"
            className="passo"
            aria-label="Mais um"
            disabled={eff.delta >= restante}
            onClick={() => definir({ units: Math.min(restante, eff.delta + 1) })}
          >
            +
          </button>
        </div>
      ) : (
        <div className="linha-campo">
          <label htmlFor="paginaAtual">Página</label>
          <input
            id="paginaAtual"
            className="campo-num campo-pagina"
            type="number"
            inputMode="numeric"
            value={escolha && escolha.page !== null ? escolha.page : String(atividade.feito)}
            onChange={(e) => definir({ page: e.target.value })}
          />
          <span className="sufixo">de {total}</span>
        </div>
      )}
      <div className="legenda">{legenda}</div>
    </div>
  )
}