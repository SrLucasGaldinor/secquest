import { catDe } from '../formato'
import type { Categoria } from '../api/atividades'
import { catPorApi } from '../arte'

/** Quadrado com o ícone da categoria. A cor vem da classe cat-* do pai ou do próprio ladrilho. */
export function Ladrilho({ categoria, tamanho }: { categoria: Categoria; tamanho: 40 | 44 | 48 }) {
  return (
    <div className={`ladrilho t${tamanho} cat-${catDe(categoria)}`}>
      <img src={catPorApi(categoria).icone} alt="" />
    </div>
  )
}