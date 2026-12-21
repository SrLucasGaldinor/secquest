import { buscarConquistas, type Conquista } from '../api/conquistas'
import { IMAGEM_DA_CONQUISTA, TROFEU } from '../arte/imagensDaLoja'
import { Barra } from '../componentes/Barra'
import { Carregando, Erro } from '../componentes/Erro'
import { SetaEsquerda } from '../componentes/Icones'
import { useApp } from '../contexto'
import { rodapeDaConquista, temBarra } from '../lojaTextos'
import { useDados } from '../useDados'

function Linha({ c, hoje }: { c: Conquista; hoje: string }) {
  return (
    <div className="conq" data-feita={c.desbloqueadaEm !== null}>
      <img src={IMAGEM_DA_CONQUISTA[c.id]} alt="" />
      <div className="conq-meio">
        <div className="conq-nome">{c.nome}</div>
        <div className="conq-desc">{c.descricao}</div>
        {temBarra(c) && (
          <div className="conq-barra">
            <Barra pct={c.porcentagem} cor="azul" />
          </div>
        )}
        <div className="conq-pe">{rodapeDaConquista(c, hoje)}</div>
      </div>
    </div>
  )
}

export function Conquistas() {
  const { resumo, ir } = useApp()
  const { dados, erro, recarregar } = useDados(buscarConquistas)

  const feitas = dados?.desbloqueadas.length ?? 0
  const pct = dados ? Math.round((100 * feitas) / dados.total) : 0
  const grupos = dados
    ? [
        { rotulo: 'desbloqueadas', itens: dados.desbloqueadas },
        { rotulo: 'bloqueadas', itens: dados.bloqueadas },
      ].filter((g) => g.itens.length > 0)
    : []

  return (
    <div className="col g20">
      <button type="button" className="btn-voltar" onClick={() => ir('perfil')}>
        <SetaEsquerda />
        <span>Perfil</span>
      </button>
      <div className="titulo-tela">
        <span className="cifrao">$</span>
        <span>Conquistas</span>
      </div>
      {erro && <Erro mensagem={erro} aoTentar={recarregar} />}
      {!erro && !dados && <Carregando />}
      {dados && (
        <div className="painel col g12">
          <div className="conq-topo conq-topo--14">
            <img className="trofeu trofeu--56" src={TROFEU} alt="" />
            <div className="conq-topo-meio">
              <div className="conq-contagem">
                {feitas}/{dados.total}
              </div>
              <div className="conq-legenda">conquistas desbloqueadas</div>
            </div>
            <div className="conq-pct conq-pct--20">{pct}%</div>
          </div>
          <Barra pct={pct} altura={12} cor="ouro" />
        </div>
      )}
      {grupos.map((g) => (
        <div key={g.rotulo} className="col g10">
          <div className="rotulo">
            <span className="marca-verde">//</span> {g.rotulo} · {g.itens.length}
          </div>
          {g.itens.map((c) => (
            <Linha key={c.id} c={c} hoje={resumo.hoje} />
          ))}
        </div>
      ))}
    </div>
  )
}
