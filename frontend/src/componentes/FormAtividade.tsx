import { useState, type FormEvent } from 'react'
import { criarAtividade, type Atividade, type Categoria, type Unidade } from '../api/atividades'
import { CATEGORIAS } from '../formato'
import { Erro } from './comuns'

const numero = (texto: string) => (texto.trim() === '' ? undefined : Number(texto.replace(',', '.')))

export function FormAtividade({
  aoCriar,
  aoCancelar,
}: {
  aoCriar: (atividade: Atividade) => void
  aoCancelar: () => void
}) {
  const [categoria, setCategoria] = useState<Categoria>('ESTUDO')
  const [nome, setNome] = useState('')
  const [unidade, setUnidade] = useState<Unidade>('AULAS')
  const [quantidade, setQuantidade] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    setErro('')
    const valor = numero(quantidade)
    // Texto que não é número não pode virar "sem valor" em silêncio.
    if (valor !== undefined && !Number.isFinite(valor)) {
      setErro('Digite somente números, como 40 ou 1,5.')
      return
    }
    setEnviando(true)
    try {
      aoCriar(
        await criarAtividade({
          categoria,
          nome,
          unidade: categoria === 'ESTUDO' ? unidade : undefined,
          total: categoria === 'PROJETO' ? undefined : valor,
          estimativaHoras: categoria === 'PROJETO' ? valor : undefined,
        }),
      )
    } catch (e) {
      setErro((e as Error).message)
      setEnviando(false)
    }
  }

  return (
    <form className="formulario" onSubmit={enviar} noValidate>
      <label>
        Categoria
        <select
          value={categoria}
          onChange={(e) => {
            setCategoria(e.target.value as Categoria)
            setQuantidade('')
          }}
        >
          {Object.entries(CATEGORIAS).map(([valor, rotulo]) => (
            <option key={valor} value={valor}>
              {rotulo}
            </option>
          ))}
        </select>
      </label>

      <label>
        Nome
        <input value={nome} maxLength={100} onChange={(e) => setNome(e.target.value)} />
      </label>

      {categoria === 'ESTUDO' && (
        <label>
          Unidade
          <select value={unidade} onChange={(e) => setUnidade(e.target.value as Unidade)}>
            <option value="AULAS">Aulas</option>
            <option value="SALAS">Salas</option>
          </select>
        </label>
      )}

      <label>
        {categoria === 'ESTUDO' && 'Total de aulas ou salas'}
        {categoria === 'LEITURA' && 'Total de páginas'}
        {categoria === 'PROJETO' && 'Estimativa em horas (opcional)'}
        <input
          type="text"
          inputMode={categoria === 'PROJETO' ? 'decimal' : 'numeric'}
          value={quantidade}
          onChange={(e) => setQuantidade(e.target.value)}
        />
      </label>

      {erro && <Erro mensagem={erro} />}

      <div className="botoes">
        <button type="submit" className="principal" disabled={enviando}>
          Criar atividade
        </button>
        <button type="button" onClick={aoCancelar}>
          Cancelar
        </button>
      </div>
    </form>
  )
}
