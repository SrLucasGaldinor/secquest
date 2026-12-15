import type { Resumo } from '../api/resumo'
import { Barra } from './comuns'

export function NivelXp({ resumo }: { resumo: Resumo }) {
  return (
    <>
      <div className="linha">
        <span className="destaque grande">Nível {resumo.nivel}</span>
        <span className="mono">{resumo.rank.titulo}</span>
      </div>
      <Barra valor={resumo.xpNoNivel} maximo={resumo.xpDoNivel} rotulo="XP do nível" />
      <p className="suave mono">
        {resumo.xpNoNivel} / {resumo.xpDoNivel} XP
      </p>
    </>
  )
}
