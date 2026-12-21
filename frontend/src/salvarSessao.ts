import type { Atividade } from './api/atividades'
import { criarRegistro } from './api/registros'
import { buscarResumo } from './api/resumo'
import type { Flash } from './contexto'
import { fmtMin, progEff, unitOf, type Escolha } from './formato'
import { RANKS } from './ranks'
import { catPorApi } from './arte'

/**
 * Salva uma sessão e monta o aviso verde. Quem calcula XP, nível, rank e ofensiva é o servidor:
 * a tela só compara o resumo de antes com o de depois.
 */
export async function salvarSessao(
  atividade: Atividade,
  minutos: number,
  escolha: Escolha | null,
): Promise<Flash> {
  const antes = await buscarResumo()
  const ef = progEff(atividade, escolha)
  const registro = await criarRegistro({
    atividadeId: atividade.id,
    minutos,
    unidadesConcluidas: atividade.categoria === 'ESTUDO' && ef.delta > 0 ? ef.delta : undefined,
    paginaAtual: atividade.categoria === 'LEITURA' && ef.delta > 0 ? ef.done : undefined,
  })
  const depois = await buscarResumo()

  const ganho = depois.xpTotal - antes.xpTotal
  const subiu = depois.nivel > antes.nivel
  const concluiuAgora = atividade.categoria !== 'PROJETO' && !atividade.concluida && ef.finishNow
  const frases: string[] = []
  if (subiu) frases.push(`+${ganho} XP.`)
  if (registro.bonusXp > 0) frases.push(`Bônus da Loja: +${registro.bonusXp} XP.`)
  if (depois.rank.indice > antes.rank.indice) {
    frases.push(`Novo rank: ${RANKS[Math.min(depois.rank.indice, RANKS.length - 1)].titulo}.`)
  }
  for (const categoria of registro.missoesCumpridas) {
    frases.push(`Missão cumprida: ${catPorApi(categoria).missao}.`)
  }
  if (registro.circuitosGanhos > 0) frases.push(`Dia perfeito: +${registro.circuitosGanhos} circuitos.`)
  if (concluiuAgora) {
    frases.unshift(`Concluída: ${atividade.nome}.`)
  } else if (atividade.categoria !== 'PROJETO' && ef.delta > 0) {
    frases.unshift(`${atividade.nome}: ${ef.done}/${atividade.total} ${unitOf(atividade)}.`)
  }
  if (!antes.ofensiva.registrouHoje) {
    const n = depois.ofensiva.atual
    frases.push(`Ofensiva garantida: ${n} ${n === 1 ? 'dia.' : 'dias.'}`)
  }
  return {
    tag: 'REGISTRO SALVO',
    title: subiu ? `Nível ${depois.nivel} desbloqueado` : `+${ganho} XP`,
    detail: frases.join(' ') || `Sessão salva: ${fmtMin(minutos)} em ${atividade.nome}.`,
  }
}