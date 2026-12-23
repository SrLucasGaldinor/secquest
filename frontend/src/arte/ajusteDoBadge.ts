// GERADO a partir de docs/arte/loja/manifesto-loja-final.json (campo ajuste_vertical_256). Nao editar a mao.
//
// Deslocamento vertical de cada badge equipado, em px da imagem de 256 x 256.
// Positivo DESCE, negativo SOBE. O peso visual do desenho (centro de massa do miolo, sem o contorno branco)
// vai para o centro das maiusculas do titulo do rank (opcao B, Z16). Em CSS: translateY(valor * largura / 256).
// Id sem entrada vale 0.
export const AJUSTE_VERTICAL_DO_BADGE: Record<string, number> = {
  green: -7.9,
  blue: -8.2,
  white: -8.3,
  gray: -7.9,
  red: -7.9,
  purple: -8.1,
  black: -7.9,
  cadeado: -20.4,
  chave: 7.3,
  terminal: 0,
  pendrive: -4.4,
  escudo: 5.4,
  bug: -9.9,
  firewall: -24.0,
  digital: 0.3,
  wifi: 11.4,
  placa: 0,
  servidor: 0.8,
  ctf: 13.5,
  honeypot: 2.0,
  osint: 14.5,
  radar: -0.2,
  cripto: -0.3,
  cofre: -0.6,
  caveira: 6.5,
  troia: -4.0,
  chuva: 13.8,
  mascara: 4.2,
  dragao: -7.8,
  root: -21.5,
  bomba: -16.6,
}
