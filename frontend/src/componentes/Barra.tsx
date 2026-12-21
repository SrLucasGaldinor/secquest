type Props = {
  pct: number
  /** Altura da barra em px; o padrão do protótipo é 8. */
  altura?: 6 | 8 | 10 | 12
  /** Cor do preenchimento; sem valor usa a cor da categoria (classe cat-*) ou o verde. */
  cor?: 'verde' | 'ambar' | 'ouro' | 'azul'
  listras?: boolean
}

/** Barra de progresso. O preenchimento tem pelo menos 4 px quando há algum progresso. */
export function Barra({ pct, altura = 8, cor, listras = false }: Props) {
  const classes = ['barra', altura !== 8 ? `barra--${altura}` : ''].filter(Boolean).join(' ')
  const fill = cor ? `barra-fill barra-fill--${cor}` : 'barra-fill'
  return (
    <div className={classes}>
      <div className={fill} style={{ width: `${pct}%`, minWidth: pct > 0 ? '4px' : '0' }} />
      {listras && <div className="barra-listras" />}
    </div>
  )
}