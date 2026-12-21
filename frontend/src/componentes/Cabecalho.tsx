import type { Resumo } from '../api/resumo'
import { chamaAcesa, chamaApagada } from '../arte'
import { useApp, type Aba } from '../contexto'
import { estadoDaOfensiva } from '../formato'
import { Chip, Escudo } from './Icones'

/** Antes do primeiro carregamento só aparece a marca; os chips entram com o resumo. */
export function Cabecalho({ resumo }: { resumo: Resumo | null }) {
  const chama = resumo && estadoDaOfensiva(resumo.ofensiva) === 'inativa' ? chamaApagada : chamaAcesa
  return (
    <div className="topo">
      <div className="marca">
        <Escudo />
        <div className="marca-nome">
          secquest<span className="cursor">_</span>
        </div>
      </div>
      {resumo && (<div className="chips">
        <div className="chip chip--ofensiva">
          <img src={chama} alt="" />
          <span>{resumo.ofensiva.atual}</span>
        </div>
        <div className="chip chip--nivel">
          <small>LV</small>
          <span>{resumo.nivel}</span>
        </div>
        <div className="chip chip--circuitos">
          <Chip tamanho={18} />
          <span>{resumo.circuitos}</span>
        </div>
      </div>)}
    </div>
  )
}

const ABAS = [
  { rota: 'missoes', nome: 'Missões' },
  { rota: 'logs', nome: 'Logs' },
  { rota: 'perfil', nome: 'Perfil' },
  { rota: 'loja', nome: 'Loja' },
] as const

export function Abas({ atual }: { atual: Aba }) {
  const { irParaAba } = useApp()
  return (
    <div className="abas">
      {ABAS.map((a) => (
        <button
          key={a.rota}
          type="button"
          className="aba"
          aria-pressed={a.rota === atual}
          onClick={() => irParaAba(a.rota)}
        >
          {a.nome}
        </button>
      ))}
    </div>
  )
}