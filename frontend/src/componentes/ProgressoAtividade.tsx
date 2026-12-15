import type { Atividade } from '../api/atividades'
import { CATEGORIAS, textoDoProgresso } from '../formato'
import { Barra } from './comuns'

export function ProgressoAtividade({ atividade }: { atividade: Atividade }) {
  const projeto = atividade.categoria === 'PROJETO'
  const maximo = (projeto ? atividade.estimativaMinutos : atividade.total) ?? 0
  const valor = projeto ? atividade.minutosRegistrados : atividade.feito

  return (
    <div className="progresso">
      <div className="linha">
        <strong>{atividade.nome}</strong>
        <span className="mono">{textoDoProgresso(atividade)}</span>
      </div>
      {maximo > 0 && <Barra valor={valor} maximo={maximo} rotulo={`Progresso de ${atividade.nome}`} />}
      <span className="suave">{CATEGORIAS[atividade.categoria]}</span>
    </div>
  )
}
