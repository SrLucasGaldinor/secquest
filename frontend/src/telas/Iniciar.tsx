import { AJUDA_CATEGORIAS } from '../ajudas'
import { useState } from 'react'
import { criarAtividade } from '../api/atividades'
import { CATS } from '../arte'
import { BotaoAjuda } from '../componentes/Ajuda'
import { Erro } from '../componentes/Erro'
import { Play, SetaEsquerda } from '../componentes/Icones'
import { guardarCronometro } from '../componentes/cronometro'
import { useApp } from '../contexto'

const MARCADORES = {
  estudo: 'Ex.: trilha do TryHackMe, curso da Security+',
  leitura: 'Ex.: nome do livro',
  projeto: 'Ex.: Servidor DHCP',
} as const

export function Iniciar() {
  const { estado, mudar, atividades, recarregar, ir, mudarCronometro } = useApp()
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  const cat = CATS.find((c) => c.id === estado.cat) ?? CATS[0]
  const lista = atividades.filter((a) => a.categoria === cat.api && !a.concluida)
  const escolhida = lista.find((a) => a.id === estado.atividadeId) ?? null

  const nome = estado.novoNome.trim()
  const total = parseInt(estado.novoTotal, 10)
  const horas = parseFloat(estado.novoTotal.replace(',', '.'))
  const podeAdicionar =
    !!nome && (cat.id === 'projeto' ? horas > 0 && horas <= 10000 : total > 0 && total <= 100000)
  const rotuloDoTotal =
    cat.id === 'projeto'
      ? 'Tempo estimado'
      : cat.id === 'leitura'
        ? 'Total de páginas'
        : estado.novaUnidade === 'AULAS'
          ? 'Total de aulas'
          : 'Total de salas'

  function escolherCategoria(id: typeof estado.cat) {
    mudar({ cat: id, atividadeId: null, novoNome: '', novoTotal: '' })
    setErro('')
  }

  async function adicionar() {
    if (!podeAdicionar || enviando) return
    // Nome repetido em andamento na mesma categoria: seleciona a que já existe (o servidor também recusa).
    const repetida = lista.find((a) => a.nome.toLowerCase() === nome.toLowerCase())
    if (repetida) {
      mudar({ atividadeId: repetida.id, prog: null, novoNome: '', novoTotal: '' })
      return
    }
    setEnviando(true)
    try {
      const criada = await criarAtividade(
        cat.id === 'projeto'
          ? { categoria: cat.api, nome, estimativaHoras: horas }
          : cat.id === 'leitura'
            ? { categoria: cat.api, nome, total }
            : { categoria: cat.api, nome, unidade: estado.novaUnidade, total },
      )
      recarregar()
      mudar({ atividadeId: criada.id, prog: null, novoNome: '', novoTotal: '' })
      setErro('')
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Não foi possível criar a atividade.')
    } finally {
      setEnviando(false)
    }
  }

  function iniciarCronometro() {
    if (!escolhida) return
    const c = { atividadeId: escolhida.id, inicio: Date.now(), acumulado: 0 }
    guardarCronometro(c)
    mudarCronometro(c)
    mudar({ prog: null, confirmaDescarte: false, flash: null })
    ir('cronometro')
  }

  return (
    <div className="col g22">
      <button
        type="button"
        className="btn-voltar"
        onClick={() => {
          mudar({ atividadeId: null, novoNome: '', novoTotal: '' })
          ir('missoes')
        }}
      >
        <SetaEsquerda />
        <span>Voltar</span>
      </button>

      <div className="titulo-tela">
        <span className="cifrao">$</span>
        <span>Iniciar atividade</span>
        <BotaoAjuda ajuda={AJUDA_CATEGORIAS} />
      </div>

      <div className="grade-3 grade-3--10" role="group" aria-label="Categoria">
        {CATS.map((c) => (
          <button
            key={c.id}
            type="button"
            className={`cat-botao cat-${c.id}`}
            aria-pressed={c.id === cat.id}
            onClick={() => escolherCategoria(c.id)}
          >
            <div className={`ladrilho t44 cat-${c.id}`}>
              <img src={c.icone} alt="" />
            </div>
            <span>{c.rotulo}</span>
          </button>
        ))}
      </div>

      <div className="col g10">
        <div className="rotulo">
          <span className="marca-verde">//</span> atividades · {cat.rotulo}
        </div>
        {lista.length === 0 && (
          <div className="vazio">&gt; nenhuma atividade em andamento em {cat.rotulo}. Adicione uma abaixo.</div>
        )}
        {lista.map((a) => (
          <button
            key={a.id}
            type="button"
            className="opcao-atividade"
            aria-pressed={a.id === estado.atividadeId}
            onClick={() => mudar({ atividadeId: a.id, prog: null })}
          >
            <div className="radio">
              <i />
            </div>
            <div className="nome">{a.nome}</div>
          </button>
        ))}
      </div>

      <div className="col g8">
        <label htmlFor="novaAtividade" className="rotulo">
          <span className="marca-verde">//</span> nova atividade
        </label>
        <div className="col g10">
          <input
            id="novaAtividade"
            className="campo"
            type="text"
            placeholder={MARCADORES[cat.id]}
            value={estado.novoNome}
            onChange={(e) => mudar({ novoNome: e.target.value })}
          />
          {cat.id === 'estudo' && (
            <div className="grade-2" role="group" aria-label="Unidade">
              {(
                [
                  ['SALAS', 'Salas'],
                  ['AULAS', 'Aulas'],
                ] as const
              ).map(([valor, rotulo]) => (
                <button
                  key={valor}
                  type="button"
                  className="opcao"
                  aria-pressed={estado.novaUnidade === valor}
                  onClick={() => mudar({ novaUnidade: valor })}
                >
                  {rotulo}
                </button>
              ))}
            </div>
          )}
          <div className="linha-campo">
            <label htmlFor="totalNovo">{rotuloDoTotal}</label>
            <input
              id="totalNovo"
              className="campo-num w110"
              type={cat.id === 'projeto' ? 'text' : 'number'}
              inputMode="decimal"
              min={cat.id === 'projeto' ? undefined : 0}
              step={cat.id === 'projeto' ? undefined : 'any'}
              value={estado.novoTotal}
              onChange={(e) => mudar({ novoTotal: e.target.value })}
            />
            {cat.id === 'projeto' && <span className="sufixo">horas</span>}
          </div>
          <button type="button" className="btn-adicionar" disabled={!podeAdicionar || enviando} onClick={adicionar}>
            Adicionar
          </button>
          {erro && <Erro mensagem={erro} />}
        </div>
      </div>

      <div className="col g10">
        <button type="button" className="btn btn--primario" disabled={!escolhida} onClick={iniciarCronometro}>
          <Play />
          <span>Iniciar cronômetro</span>
        </button>
        <button type="button" className="btn-link" disabled={!escolhida} onClick={() => ir('manual')}>
          Lançar o tempo manualmente
        </button>
      </div>
    </div>
  )
}