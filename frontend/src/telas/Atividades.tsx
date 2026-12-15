import { useState, type FormEvent } from 'react'
import { editarAtividade, listarAtividades, type Atividade } from '../api/atividades'
import { Carregando, Cartao, Erro, Vazio } from '../componentes/comuns'
import { FormAtividade } from '../componentes/FormAtividade'
import { ProgressoAtividade } from '../componentes/ProgressoAtividade'
import { useDados } from '../useDados'

function ItemAtividade({ atividade, aoSalvar }: { atividade: Atividade; aoSalvar: () => void }) {
  const [editando, setEditando] = useState(false)
  const [nome, setNome] = useState('')
  const [total, setTotal] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  const temTotal = atividade.categoria !== 'PROJETO'

  function abrir() {
    setNome(atividade.nome)
    setTotal(String(atividade.total ?? ''))
    setErro('')
    setEditando(true)
  }

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      // Total vazio vira 0, para o servidor recusar em vez de ignorar.
      await editarAtividade(atividade.id, { nome, total: temTotal ? Number(total) : undefined })
      setEditando(false)
      aoSalvar()
    } catch (e) {
      setErro((e as Error).message)
    }
    setEnviando(false)
  }

  return (
    <li>
      <ProgressoAtividade atividade={atividade} />
      {editando ? (
        <form className="formulario" onSubmit={salvar} noValidate>
          <label>
            Nome
            <input value={nome} maxLength={100} onChange={(e) => setNome(e.target.value)} />
          </label>
          {temTotal && (
            <label>
              Total
              <input
                type="number"
                inputMode="numeric"
                value={total}
                onChange={(e) => setTotal(e.target.value)}
              />
            </label>
          )}
          {erro && <Erro mensagem={erro} />}
          <div className="botoes">
            <button type="submit" className="principal" disabled={enviando}>
              Salvar
            </button>
            <button type="button" onClick={() => setEditando(false)}>
              Cancelar
            </button>
          </div>
        </form>
      ) : (
        <button type="button" className="discreto" onClick={abrir}>
          Editar
        </button>
      )}
    </li>
  )
}

export function Atividades() {
  const { dados, erro, carregando, recarregar } = useDados(listarAtividades)
  const [criando, setCriando] = useState(false)

  if (carregando) return <Carregando />
  if (!dados) return <Erro mensagem={erro ?? ''} tentar={recarregar} />

  const grupos = [
    { titulo: 'Ativas', itens: dados.filter((a) => !a.concluida), vazio: 'Nenhuma atividade ativa.' },
    { titulo: 'Concluídas', itens: dados.filter((a) => a.concluida), vazio: 'Nada concluído ainda.' },
  ]

  return (
    <>
      {criando ? (
        <Cartao titulo="Nova atividade">
          <FormAtividade
            aoCancelar={() => setCriando(false)}
            aoCriar={() => {
              setCriando(false)
              recarregar()
            }}
          />
        </Cartao>
      ) : (
        <button type="button" className="principal" onClick={() => setCriando(true)}>
          Nova atividade
        </button>
      )}

      {grupos.map((grupo) => (
        <Cartao key={grupo.titulo} titulo={grupo.titulo}>
          {grupo.itens.length === 0 && <Vazio>{grupo.vazio}</Vazio>}
          <ul className="lista">
            {grupo.itens.map((a) => (
              <ItemAtividade key={a.id} atividade={a} aoSalvar={recarregar} />
            ))}
          </ul>
        </Cartao>
      ))}
    </>
  )
}
