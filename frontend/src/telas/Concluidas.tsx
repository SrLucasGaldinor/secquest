import { CATS } from '../arte'
import { SetaDireita, SetaEsquerda } from '../componentes/Icones'
import { Ladrilho } from '../componentes/Ladrilho'
import { useApp } from '../contexto'
import { fmtMin, plural, textoDoProgresso } from '../formato'

export function Concluidas() {
  const { mudar, atividades, ir } = useApp()
  const concluidas = atividades.filter((a) => a.concluida)

  return (
    <div className="col g20">
      <button type="button" className="btn-voltar" onClick={() => ir('logs')}>
        <SetaEsquerda />
        <span>Logs</span>
      </button>

      <div className="col g6">
        <div className="titulo-tela">
          <span className="cifrao">$</span>
          <span>Concluídas</span>
        </div>
        <div className="legenda">{plural(concluidas.length, 'atividade concluída', 'atividades concluídas')}</div>
      </div>

      {CATS.map((c) => {
        // A mais recente primeiro; sem sessão fica por último.
        const lista = concluidas
          .filter((a) => a.categoria === c.api)
          .sort((x, y) => (y.ultimaSessao ?? '').localeCompare(x.ultimaSessao ?? ''))
        if (lista.length === 0) return null
        return (
          <div key={c.id} className={`col g10 cat-${c.id}`}>
            <div className="rotulo grupo-topo">
              <span>
                <span className="marca-cat">//</span> {c.rotulo}
              </span>
              <span>{lista.length}</span>
            </div>
            {lista.map((a) => (
              <button key={a.id} type="button" className="linha-concl" onClick={() => mudar({ detalheId: a.id })}>
                <Ladrilho categoria={a.categoria} tamanho={40} />
                <div className="linha-concl-meio">
                  <div className="linha-concl-topo">
                    <span className="nome-atividade">{a.nome}</span>
                    <span className="tempo-atividade">{textoDoProgresso(a)}</span>
                  </div>
                  <div className="linha-concl-sub">
                    {fmtMin(a.minutosRegistrados)} · {plural(a.sessoes, 'sessão', 'sessões')}
                  </div>
                </div>
                <SetaDireita />
              </button>
            ))}
          </div>
        )
      })}
    </div>
  )
}