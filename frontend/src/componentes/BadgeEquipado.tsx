import { IMAGEM_DO_BADGE } from '../arte/imagensDaLoja'
import { useApp } from '../contexto'

/**
 * O badge equipado, ao lado do nome do rank.
 * `largura` é o tamanho do protótipo (30 ou 38); o desenho final é maior e usa margem negativa
 * (veja `.badge-equipado` em index.css).
 */
export function BadgeEquipado({ largura }: { largura: 30 | 38 }) {
  const { resumo } = useApp()
  const badge = resumo.badgeEquipado
  if (!badge) return null
  return <img className={`badge-equipado badge-equipado--${largura}`} src={IMAGEM_DO_BADGE[badge.id]} alt={badge.nome} />
}
