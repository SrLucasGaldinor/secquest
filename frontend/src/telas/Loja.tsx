import { useState } from 'react'
import { acaoDoBadge, buscarLoja, comprarBonus, type BadgeNaLoja, type Bonus, type Loja as DadosDaLoja } from '../api/loja'
import { ajudaDaSemana, ajudaDoBonus } from '../ajudas'
import { avatarDoRank } from '../arte'
import { IMAGEM_DO_BADGE, IMAGEM_DO_BONUS } from '../arte/imagensDaLoja'
import { BadgeEquipado } from '../componentes/BadgeEquipado'
import { BotaoAjuda } from '../componentes/Ajuda'
import { Carregando, Erro } from '../componentes/Erro'
import { CadeadoDoBonus, Chip } from '../componentes/Icones'
import { useApp } from '../contexto'
import { plural } from '../formato'
import { dadosDoHeroi } from '../heroi'
import { botaoDoBadge, botaoDoBonus } from '../lojaTextos'
import { useDados } from '../useDados'

function CartaoDoBadge({ b, saldo, ocupado, agir }: {
  b: BadgeNaLoja
  saldo: number
  ocupado: boolean
  agir: (acao: 'comprar' | 'equipar' | 'remover') => void
}) {
  const alcanca = saldo >= b.preco
  const semSaldo = !b.adquirido && !alcanca
  const estilo = b.equipado ? 'equipado' : b.adquirido ? 'meu' : 'venda'
  return (
    <div className="badge" data-estado={estilo}>
      <div className="badge-selo">{b.equipado && <span>EQUIPADO</span>}</div>
      <img src={IMAGEM_DO_BADGE[b.id]} alt="" />
      <div className="badge-nome">{b.nome}</div>
      <div className={`preco ${b.adquirido ? 'preco--meu' : alcanca ? '' : 'preco--caro'}`}>
        {!b.adquirido && <Chip />}
        <span>{b.adquirido ? 'adquirido' : b.preco}</span>
      </div>
      <button
        type="button"
        className={`btn-loja ${b.equipado ? 'btn-loja--remover' : b.adquirido ? 'btn-loja--equipar' : alcanca ? 'btn-loja--comprar' : ''}`}
        disabled={semSaldo || ocupado}
        onClick={() => agir(b.equipado ? 'remover' : b.adquirido ? 'equipar' : 'comprar')}
      >
        {botaoDoBadge(b, saldo)}
      </button>
    </div>
  )
}

function CartaoDoBonus({ b, loja, ocupado, comprar }: {
  b: Bonus
  loja: DadosDaLoja
  ocupado: boolean
  comprar: () => void
}) {
  const semOfensiva = loja.ofensiva < b.ofensivaMinima
  const rotulo = botaoDoBonus(b, loja)
  const pode = rotulo === 'Comprar'
  return (
    <div className="bonus" data-trancado={semOfensiva}>
      <div className="bonus-topo">
        <img className="bonus-mult" src={IMAGEM_DO_BONUS[b.multiplicador]} alt={`${b.multiplicador}X`} />
        <div className="bonus-meio">
          <div className="bonus-titulo">
            {b.nome} de XP em {b.multiplicador === 2 ? 'Dobro' : 'Triplo'}
          </div>
          <div className={semOfensiva ? 'bonus-cadeado bonus-cadeado--trancado' : 'bonus-cadeado'}>
            <CadeadoDoBonus aberto={!semOfensiva} />
            <span>{semOfensiva ? `Liberado com ${b.ofensivaMinima} dias de ofensiva` : 'Liberado'}</span>
          </div>
        </div>
        <BotaoAjuda ajuda={ajudaDoBonus(b, loja.ofensiva)} canto />
      </div>
      <div className="bonus-compra">
        <div className={pode ? 'preco preco--16' : 'preco preco--16 preco--caro'}>
          <Chip />
          <span>{b.preco}</span>
        </div>
        <div className="bonus-botao">
          <button
            type="button"
            className={pode ? 'btn-loja btn-loja--comprar' : 'btn-loja'}
            disabled={!pode || ocupado}
            onClick={comprar}
          >
            {rotulo}
          </button>
        </div>
      </div>
    </div>
  )
}

export function Loja() {
  const { estado, mudar, resumo, recarregar } = useApp()
  const busca = useDados(buscarLoja)
  // A resposta da compra já é a Loja nova; vale até a próxima busca.
  const [depois, setDepois] = useState<{ base: DadosDaLoja | undefined; loja: DadosDaLoja } | null>(null)
  const [erro, setErro] = useState('')
  const [ocupado, setOcupado] = useState(false)
  const loja = depois && depois.base === busca.dados ? depois.loja : busca.dados
  const heroi = dadosDoHeroi(resumo)

  async function agir(acao: () => Promise<DadosDaLoja>, aviso: { titulo: string; detalhe: string } | null) {
    if (ocupado) return
    setOcupado(true)
    setErro('')
    try {
      const nova = await acao()
      setDepois({ base: busca.dados, loja: nova })
      mudar({ lojaAviso: aviso })
      // Saldo, badge equipado e conquistas mudam no cabeçalho e nas outras telas.
      recarregar()
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Não foi possível concluir a compra.')
    } finally {
      setOcupado(false)
    }
  }

  const aba = (qual: 'badges' | 'xp', nome: string) => (
    <button
      type="button"
      className="aba"
      aria-pressed={estado.lojaAba === qual}
      onClick={() => {
        setErro('')
        mudar({ lojaAba: qual, lojaAviso: null, ajuda: null })
      }}
    >
      {nome}
    </button>
  )

  return (
    <div className="col g16">
      <div className="painel loja-saldo">
        <img className="loja-avatar" src={avatarDoRank(resumo.rank.indice)} alt="" />
        <div className="col g6 loja-saldo-meio">
          <div className="rotulo">seu saldo</div>
          <div className="saldo">
            <Chip tamanho={30} />
            <span>{resumo.circuitos}</span>
          </div>
          <div className="rank-linha">
            <div className="rank-nome rank-nome--17">{heroi.rank.titulo}</div>
            <BadgeEquipado largura={30} />
          </div>
          <div className="loja-equipado">
            {resumo.badgeEquipado ? `Equipado: ${resumo.badgeEquipado.nome}` : 'Nenhum badge equipado'}
          </div>
        </div>
      </div>

      <div className="abas abas--2">
        {aba('badges', 'Badges')}
        {aba('xp', 'XP')}
      </div>

      {busca.erro && <Erro mensagem={busca.erro} aoTentar={busca.recarregar} />}
      {!busca.erro && !loja && <Carregando />}
      {erro && <Erro mensagem={erro} />}

      {loja && estado.lojaAba === 'badges' && (
        <div className="col g20">
          {loja.grupos.map((g) => (
            <div key={g.id} className="col g10">
              <div className="rotulo">
                <span className="marca-verde">//</span> badges · {g.nome} · {g.badges.filter((b) => b.adquirido).length}/
                {g.badges.length}
              </div>
              <div className="grade-badges">
                {g.badges.map((b) => (
                  <CartaoDoBadge
                    key={b.id}
                    b={b}
                    saldo={loja.saldo}
                    ocupado={ocupado}
                    agir={(acao) => agir(() => acaoDoBadge(b.id, acao), null)}
                  />
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      {loja && estado.lojaAba === 'xp' && (
        <div className="col g16">
          <div className="painel loja-semana">
            <div className="col g4">
              <div className="rotulo">ofensiva atual</div>
              <div className="loja-numero loja-numero--ambar">{plural(loja.ofensiva, 'dia', 'dias')}</div>
            </div>
            <div className="col g4 loja-semana-direita">
              <div className="loja-semana-rotulo">
                <div className="rotulo">compras na semana</div>
                <BotaoAjuda
                  ajuda={ajudaDaSemana(
                    loja.limiteNormal,
                    loja.limiteAlto,
                    loja.ofensivaDoLimiteAlto,
                    loja.limiteDaSemana,
                    loja.ofensiva,
                  )}
                />
              </div>
              <div className="loja-numero">
                {loja.comprasNaSemana}/{loja.limiteDaSemana}
              </div>
            </div>
          </div>

          {estado.lojaAviso && (
            <div className="aviso" role="status">
              <div className="aviso-titulo aviso-titulo--16">[ OK ] {estado.lojaAviso.titulo}</div>
              <div className="aviso-detalhe aviso-detalhe--14">{estado.lojaAviso.detalhe}</div>
            </div>
          )}

          {loja.fila.length > 0 && (
            <div className="painel fila col g8">
              <div className="rotulo rotulo--linha">
                <span>
                  <span className="marca-verde">//</span> fila de bônus
                </span>
                <span className="fila-total">{loja.fila.reduce((a, f) => a + f.restanteMinutos, 0)} Min de bônus</span>
              </div>
              {loja.fila.map((f) => (
                <div key={f.id} className="fila-linha">
                  <div className="fila-nome">{f.nome}</div>
                  <div className="fila-resta">
                    {f.restanteMinutos} / {f.totalMinutos} Min
                  </div>
                </div>
              ))}
            </div>
          )}

          <div className="rotulo">
            <span className="marca-verde">//</span> bônus de XP
          </div>
          {loja.bonus.map((b) => (
            <CartaoDoBonus
              key={b.id}
              b={b}
              loja={loja}
              ocupado={ocupado}
              comprar={() =>
                agir(() => comprarBonus(b.id), {
                  titulo: `${b.nome} comprado`,
                  detalhe: 'Entrou na fila. O bônus vale a partir da próxima sessão que você registrar.',
                })
              }
            />
          ))}
        </div>
      )}
    </div>
  )
}
