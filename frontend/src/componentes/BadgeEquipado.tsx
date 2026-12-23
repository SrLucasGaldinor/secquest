import { AJUSTE_VERTICAL_DO_BADGE } from '../arte/ajusteDoBadge'
import { IMAGEM_DO_BADGE } from '../arte/imagensDaLoja'
import { useApp } from '../contexto'

/**
 * O badge equipado, ao lado do nome do rank.
 * `largura` é o tamanho do protótipo (30 ou 38); o desenho final é maior e usa margem negativa
 * (veja `.badge-equipado` em index.css). `--ajuste` leva o deslocamento vertical do badge (px em 256,
 * positivo desce); a conta com a largura real é feita no CSS.
 */
export function BadgeEquipado({ largura }: { largura: 30 | 38 }) {
  const { resumo } = useApp()
  const badge = resumo.badgeEquipado
  if (!badge) return null
  const estilo = { '--ajuste': AJUSTE_VERTICAL_DO_BADGE[badge.id] ?? 0 } as React.CSSProperties
  return (
    <img
      className={`badge-equipado badge-equipado--${largura}`}
      style={estilo}
      src={IMAGEM_DO_BADGE[badge.id]}
      alt={badge.nome}
    />
  )
}
