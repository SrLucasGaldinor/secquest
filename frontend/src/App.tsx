import { useCallback, useEffect, useMemo, useState, useSyncExternalStore } from 'react'
import { listarAtividades } from './api/atividades'
import { buscarResumo } from './api/resumo'
import { PopupAjuda } from './componentes/Ajuda'
import { Abas, Cabecalho } from './componentes/Cabecalho'
import { Carregando, Erro } from './componentes/Erro'
import { ModalAtividade } from './componentes/ModalAtividade'
import { guardarCronometro, lerCronometro, type Cronometro as TipoCronometro } from './componentes/cronometro'
import { AppContexto, ESTADO_INICIAL, type Estado, type Rota } from './contexto'
import { Concluidas } from './telas/Concluidas'
import { Cronometro } from './telas/Cronometro'
import { Iniciar } from './telas/Iniciar'
import { Logs } from './telas/Logs'
import { Manual } from './telas/Manual'
import { Missoes } from './telas/Missoes'
import { Perfil } from './telas/Perfil'
import { useDados } from './useDados'

// Navegação com o "#" do endereço: recarregar e o botão voltar funcionam sem biblioteca.
const ROTAS: Rota[] = ['missoes', 'logs', 'perfil', 'registrar', 'cronometro', 'manual', 'concluidas']

function assinar(avisar: () => void) {
  window.addEventListener('hashchange', avisar)
  return () => window.removeEventListener('hashchange', avisar)
}

export default function App() {
  const endereco = useSyncExternalStore(assinar, () => window.location.hash)
  const resumoD = useDados(buscarResumo)
  const atividadesD = useDados(listarAtividades)
  const [estado, setEstado] = useState<Estado>(ESTADO_INICIAL)
  const [cronometro, setCronometro] = useState<TipoCronometro | null>(lerCronometro)
  const [agora, setAgora] = useState(() => Date.now())

  // Só a contagem regressiva da ofensiva usa este relógio; o fim do dia vem do servidor.
  useEffect(() => {
    const id = window.setInterval(() => setAgora(Date.now()), 30000)
    return () => window.clearInterval(id)
  }, [])

  const mudar = useCallback((parte: Partial<Estado>) => setEstado((e) => ({ ...e, ...parte })), [])
  const recarregarResumo = resumoD.recarregar
  const recarregarAtividades = atividadesD.recarregar
  const recarregar = useCallback(() => {
    recarregarResumo()
    recarregarAtividades()
  }, [recarregarResumo, recarregarAtividades])
  const ir = useCallback((rota: Rota) => {
    window.location.hash = rota
  }, [])
  const irParaAba = useCallback(
    (rota: 'missoes' | 'logs' | 'perfil') => {
      mudar({
        flash: null,
        confirmaBloqueio: false,
        ajuda: null,
        ...(rota === 'logs' ? { calOff: 0, selDia: null } : {}),
      })
      window.location.hash = rota
    },
    [mudar],
  )
  const mudarCronometro = useCallback((c: TipoCronometro | null) => {
    guardarCronometro(c)
    setCronometro(c)
  }, [])

  const pedida = endereco.replace('#', '') as Rota
  let rota: Rota = ROTAS.includes(pedida) ? pedida : 'missoes'
  // Cronômetro ativo: a tela dele é a única (como no protótipo, só se sai concluindo ou descartando).
  if (cronometro) rota = 'cronometro'
  else if (rota === 'cronometro') rota = 'registrar'
  if (rota === 'manual' && estado.atividadeId === null) rota = 'registrar'

  const resumo = resumoD.dados
  const atividades = atividadesD.dados
  const erro = resumoD.erro ?? atividadesD.erro
  const contexto = useMemo(
    () =>
      resumo && atividades
        ? { estado, mudar, resumo, atividades, recarregar, ir, irParaAba, cronometro, mudarCronometro, agora }
        : null,
    [estado, mudar, resumo, atividades, recarregar, ir, irParaAba, cronometro, mudarCronometro, agora],
  )

  const aba = rota === 'missoes' || rota === 'logs' || rota === 'perfil' ? rota : null
  return (
    <div className="pagina">
      <div className="coluna">
        <Cabecalho resumo={resumo ?? null} />
        {erro && <Erro mensagem={erro} aoTentar={recarregar} />}
        {!erro && !contexto && <Carregando />}
        {contexto && !erro && (
          <AppContexto.Provider value={contexto}>
            {aba && <Abas atual={aba} />}
            {rota === 'missoes' && <Missoes />}
            {rota === 'logs' && <Logs />}
            {rota === 'perfil' && <Perfil />}
            {rota === 'registrar' && <Iniciar />}
            {rota === 'cronometro' && <Cronometro />}
            {rota === 'manual' && <Manual />}
            {rota === 'concluidas' && <Concluidas />}
            {estado.detalheId !== null && <ModalAtividade id={estado.detalheId} />}
            <PopupAjuda />
          </AppContexto.Provider>
        )}
      </div>
    </div>
  )
}