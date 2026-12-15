import { buscarResumo, buscarTitulos } from '../api/resumo'
import { buscarSaude } from '../api/saude'
import { Carregando, Cartao, Erro } from '../componentes/comuns'
import { NivelXp } from '../componentes/NivelXp'
import { dias } from '../formato'
import { useDados } from '../useDados'

const carregarHeroi = () => Promise.all([buscarResumo(), buscarTitulos()])

function StatusDoServidor() {
  const { dados, erro, carregando, recarregar } = useDados(buscarSaude)
  return (
    <Cartao titulo="Status do servidor">
      {carregando && <Carregando />}
      {erro && <Erro mensagem={erro} />}
      {dados && (
        <p className="mono">
          Backend online · Banco {dados.banco} · versão {dados.versao}
        </p>
      )}
      <button type="button" onClick={recarregar}>
        Atualizar
      </button>
    </Cartao>
  )
}

export function Heroi() {
  const { dados, erro, carregando, recarregar } = useDados(carregarHeroi)

  if (carregando) return <Carregando />
  if (!dados) return <Erro mensagem={erro ?? ''} tentar={recarregar} />
  const [resumo, titulos] = dados

  return (
    <>
      <Cartao titulo="Herói">
        <NivelXp resumo={resumo} />
        <dl>
          <div>
            <dt>XP total</dt>
            <dd>{resumo.xpTotal}</dd>
          </div>
          <div>
            <dt>Ofensiva atual</dt>
            <dd>{dias(resumo.ofensiva.atual)}</dd>
          </div>
          <div>
            <dt>Melhor ofensiva</dt>
            <dd>{dias(resumo.ofensiva.melhor)}</dd>
          </div>
        </dl>
      </Cartao>

      <Cartao titulo="Títulos">
        <ol className="titulos">
          {titulos.map((titulo, indice) => (
            <li key={titulo} aria-current={indice === resumo.rank.indice ? 'true' : undefined}>
              {titulo}
              {indice === resumo.rank.indice && <span>atual</span>}
            </li>
          ))}
        </ol>
      </Cartao>

      <StatusDoServidor />
    </>
  )
}
