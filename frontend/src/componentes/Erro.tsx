/** Painel de erro e de carregando, no estilo mono do protótipo. */
export function Erro({ mensagem, aoTentar }: { mensagem: string; aoTentar?: () => void }) {
  return (
    <div className="painel painel--erro col g12" role="alert">
      <div className="vazio">&gt; {mensagem}</div>
      {aoTentar && (
        <button type="button" className="btn btn--sec" onClick={aoTentar}>
          Tentar de novo
        </button>
      )}
    </div>
  )
}

export const Carregando = () => <div className="vazio">&gt; carregando...</div>