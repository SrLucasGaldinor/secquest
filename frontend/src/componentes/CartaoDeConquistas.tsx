import { buscarConquistas } from '../api/conquistas'
import { IMAGEM_DA_CONQUISTA, TROFEU } from '../arte/imagensDaLoja'
import { useApp } from '../contexto'
import { fullDay } from '../lojaTextos'
import { useDados } from '../useDados'
import { Barra } from './Barra'
import { Carregando, Erro } from './Erro'
import { SetaDireita } from './Icones'

/** Resumo das conquistas no Perfil: contagem, barra, as 3 mais recentes e o atalho para a tela. */
export function CartaoDeConquistas() {
  const { resumo, ir } = useApp()
  const { dados, erro, recarregar } = useDados(buscarConquistas)
  if (erro) return <Erro mensagem={erro} aoTentar={recarregar} />
  if (!dados) return <Carregando />

  const feitas = dados.desbloqueadas.length
  const pct = Math.round((100 * feitas) / dados.total)
  return (
    <div className="painel col g14">
      <div className="conq-topo">
        <img className="trofeu trofeu--44" src={TROFEU} alt="" />
        <div className="conq-topo-meio">
          <div className="rotulo">
            <span className="marca-verde">//</span> conquistas
          </div>
          <div className="conq-resumo">
            {feitas} de {dados.total} desbloqueadas
          </div>
        </div>
        <div className="conq-pct">{pct}%</div>
      </div>
      <Barra pct={pct} altura={10} cor="ouro" />
      {feitas > 0 ? (
        <div className="col g10">
          <div className="rotulo rotulo--leve">recentes</div>
          <div className="recentes">
            {dados.desbloqueadas.slice(0, 3).map((c) => (
              <div key={c.id} className="recente">
                <img src={IMAGEM_DA_CONQUISTA[c.id]} alt="" />
                <div className="recente-nome">{c.nome}</div>
                <div className="recente-quando">{fullDay(c.desbloqueadaEm ?? resumo.hoje, resumo.hoje)}</div>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="vazio">&gt; nenhuma conquista desbloqueada ainda.</div>
      )}
      <button type="button" className="btn-ver-todas" onClick={() => ir('conquistas')}>
        <span>Ver todas as conquistas</span>
        <SetaDireita />
      </button>
    </div>
  )
}
