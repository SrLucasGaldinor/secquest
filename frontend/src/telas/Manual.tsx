import { useState } from 'react'
import { CATS } from '../arte'
import { Erro } from '../componentes/Erro'
import { SetaEsquerda } from '../componentes/Icones'
import { Ladrilho } from '../componentes/Ladrilho'
import { ProgressoDaSessao } from '../componentes/ProgressoDaSessao'
import { useApp } from '../contexto'
import { salvarSessao } from '../salvarSessao'
import { usePrevia } from '../usePrevia'

const ATALHOS: [number, string][] = [
  [15, '15 min'],
  [30, '30 min'],
  [45, '45 min'],
  [60, '1h'],
  [90, '1h 30'],
  [120, '2h'],
]

export function Manual() {
  const { estado, mudar, atividades, recarregar, ir } = useApp()
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)
  const atividade = atividades.find((a) => a.id === estado.atividadeId)
  const previa = usePrevia(atividade?.categoria ?? null, parseInt(estado.minutos, 10), 0, 300)
  if (!atividade) return null
  const cat = CATS.find((c) => c.api === atividade.categoria) ?? CATS[0]
  const minutos = parseInt(estado.minutos, 10)
  const valido = minutos > 0 && minutos <= 600
  const escolha = estado.prog && estado.prog.atividadeId === atividade.id ? estado.prog : null

  function voltar() {
    mudar({ prog: null })
    ir('registrar')
  }

  async function salvar() {
    if (!valido || !atividade || salvando) return
    setSalvando(true)
    setErro('')
    try {
      const flash = await salvarSessao(atividade, minutos, escolha)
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

  return (
    <div className="col g22">
      <button type="button" className="btn-voltar" onClick={voltar}>
        <SetaEsquerda />
        <span>Voltar</span>
      </button>

      <div className="titulo-tela">
        <span className="cifrao">$</span>
        <span>Tempo manual</span>
      </div>

      <div className={`painel sessao-cartao cat-${cat.id}`}>
        <Ladrilho categoria={atividade.categoria} tamanho={48} />
        <div className="col g2 sessao-meio">
          <div className="rotulo rotulo--leve">{cat.rotulo}</div>
          <div className="sessao-nome sessao-nome--18">{atividade.nome}</div>
        </div>
      </div>

      <div className="col g12">
        <div className="rotulo">
          <span className="marca-verde">//</span> quanto tempo?
        </div>
        <div className="grade-3" role="group" aria-label="Tempo">
          {ATALHOS.map(([valor, rotulo]) => (
            <button
              key={valor}
              type="button"
              className="opcao"
              aria-pressed={Number(estado.minutos) === valor}
              onClick={() => mudar({ minutos: String(valor) })}
            >
              {rotulo}
            </button>
          ))}
        </div>
        <div className="linha-campo">
          <label htmlFor="minutos">Outro valor (min)</label>
          <input
            id="minutos"
            className="campo-num w96"
            type="number"
            min={1}
            max={600}
            value={estado.minutos}
            onChange={(e) => mudar({ minutos: e.target.value })}
          />
        </div>
      </div>

      <ProgressoDaSessao atividade={atividade} />

      <div className="painel recompensa">
        <span className="rotulo">Recompensa</span>
        <span className="recompensa-valor">+{valido ? (previa?.xp ?? minutos) : 0} XP</span>
      </div>
      {previa && previa.bonus > 0 && (
        <div className="legenda legenda--ciano">&gt; inclui +{previa.bonus} XP de bônus da Loja</div>
      )}

      {erro && <Erro mensagem={erro} />}
      <button type="button" className="btn btn--primario" disabled={!valido || salvando} onClick={salvar}>
        Salvar registro
      </button>
    </div>
  )
}