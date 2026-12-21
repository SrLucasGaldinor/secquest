import { IMAGEM_DO_BADGE } from '../arte/imagensDaLoja'
import { useApp } from '../contexto'

/** O badge equipado, ao lado do nome do rank. */
export function BadgeEquipado({ largura }: { largura: 30 | 38 }) {
  const { resumo } = useApp()
  const badge = resumo.badgeEquipado
  if (!badge) return null
  return <img className="badge-equipado" src={IMAGEM_DO_BADGE[badge.id]} alt={badge.nome} width={largura} />
}
