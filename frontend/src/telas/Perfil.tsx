import { buscarSaude } from '../api/saude'
import { CATS } from '../arte'
import { Barra } from '../componentes/Barra'
import { Anel, BarraDeXp } from '../componentes/Heroi'
import { dadosDoHeroi } from '../heroi'
import { Ladrilho } from '../componentes/Ladrilho'
import { useApp } from '../contexto'
import { fmtMin } from '../formato'
import { useDados } from '../useDados'
import { BadgeEquipado } from '../componentes/BadgeEquipado'
import { CartaoDeConquistas } from '../componentes/CartaoDeConquistas'

// Base da barra dos atributos: 1000 horas.
const BASE_MIN = 1000 * 60

export function Perfil() {
  const { resumo } = useApp()
  const heroi = dadosDoHeroi(resumo)
  const t = resumo.totais
  const saude = useDados(buscarSaude)
  const minutos = { estudo: t.minutosEstudo, leitura: t.minutosLeitura, projeto: t.minutosProjeto }
  const melhor = resumo.ofensiva.melhor

  const estados = saude.dados
    ? `> backend ${saude.dados.status === 'ok' ? 'online' : 'com falha'} · banco ${saude.dados.banco === 'ok' ? 'ok' : 'com falha'} · versão ${saude.dados.versao}`
    : saude.erro
      ? '> servidor sem resposta'
      : '> verificando o servidor...'

  return (
    <div className="col g16">
      <div className="painel perfil-heroi">
        <Anel resumo={resumo} grande />
        <div className="col g2 alinha-centro">
          <div className="rotulo rotulo--leve">Rank atual</div>
          <div className="rank-linha rank-linha--centro">
            <div className="rank-nome rank-nome--grande">{heroi.rank.titulo}</div>
            <BadgeEquipado largura={38} />
          </div>
        </div>
        <div className="perfil-xp">
          <BarraDeXp resumo={resumo} />
          <div className="perfil-xp-textos">
            <span className="xp-rotulo">{heroi.xpRotulo}</span>
            <span>{heroi.xpProximo}</span>
          </div>
        </div>
      </div>

      <div className="painel col g18">
        <div className="rotulo">
          <span className="marca-verde">//</span> atributos
        </div>
        {CATS.map((c) => (
          <div key={c.id} className={`atributo cat-${c.id}`}>
            <Ladrilho categoria={c.api} tamanho={44} />
            <div className="atributo-meio">
              <div className="atributo-topo">
                <span>{c.atributo}</span>
                <span>{fmtMin(minutos[c.id])}</span>
              </div>
              <Barra pct={Math.min(100, Math.round((1000 * minutos[c.id]) / BASE_MIN) / 10)} />
            </div>
          </div>
        ))}
      </div>

      <div className="numeros">
        <div className="painel numero">
          <div className="numero-valor numero-valor--22">{fmtMin(t.minutosTotal)}</div>
          <div className="numero-rotulo">tempo total de estudo</div>
        </div>
        <div className="painel numero">
          <div className="numero-valor numero-valor--22">{t.diasComRegistro}</div>
          <div className="numero-rotulo">dias com registro</div>
        </div>
        <div className="painel numero">
          <div className="numero-valor numero-valor--22">{melhor}</div>
          <div className="numero-rotulo">{melhor === 1 ? 'dia: maior ofensiva' : 'dias: maior ofensiva'}</div>
        </div>
        <div className="painel numero">
          <div className="numero-valor numero-valor--22">{resumo.diasPerfeitos}</div>
          <div className="numero-rotulo">{resumo.diasPerfeitos === 1 ? 'dia perfeito' : 'dias perfeitos'}</div>
        </div>
      </div>

      <CartaoDeConquistas />

      <div className="servidor">{estados}</div>
    </div>
  )
}