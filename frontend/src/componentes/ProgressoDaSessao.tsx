import type { Atividade } from '../api/atividades'
import { useApp } from '../contexto'
import { legendaDoProgresso, progEff } from '../formato'

/** Quanto da atividade esta sessão avança. Estudo: salas ou aulas; Leitura: a página em que parou. */
export function ProgressoDaSessao({ atividade }: { atividade: Atividade }) {
  const { estado, mudar, resumo } = useApp()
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
  const legenda = legendaDoProgresso(atividade, eff)
  // Quando a missão de leitura do dia é em páginas, mostra quanto falta já contando esta sessão.
  const missao = resumo.missoes.itens.find((m) => m.categoria === 'LEITURA')
  let dica = ''
  if (atividade.categoria === 'LEITURA' && missao?.tipo === 'PAGINAS') {
    const paginas = missao.atual + eff.delta
    const situacao = paginas >= missao.meta ? 'cumprida' : `faltam ${missao.meta - paginas}`
    dica = `> missão de hoje: ${paginas}/${missao.meta} pgs · ${situacao}`
  }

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
      {dica && <div className="legenda legenda--leitura">{dica}</div>}
    </div>
  )
}