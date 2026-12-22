import avatar01 from './arte/avatar-01.webp'
import avatar02 from './arte/avatar-02.webp'
import avatar03 from './arte/avatar-03.webp'
import avatar04 from './arte/avatar-04.webp'
import avatar05 from './arte/avatar-05.webp'
import avatar06 from './arte/avatar-06.webp'
import avatar07 from './arte/avatar-07.webp'
import avatar08 from './arte/avatar-08.webp'
import avatar09 from './arte/avatar-09.webp'
import avatar10 from './arte/avatar-10.webp'
import avatar11 from './arte/avatar-11.webp'
import avatar12 from './arte/avatar-12.webp'
import avatar13 from './arte/avatar-13.webp'
import avatar14 from './arte/avatar-14.webp'
import avatar15 from './arte/avatar-15.webp'
import avatar16 from './arte/avatar-16.webp'
import avatar17 from './arte/avatar-17.webp'
import avatar18 from './arte/avatar-18.webp'
import avatar19 from './arte/avatar-19.webp'
import avatar20 from './arte/avatar-20.webp'
import chamaAcesa from './arte/chama-acesa.svg'
import chamaApagada from './arte/chama-apagada.svg'
import iconeEstudo from './arte/categoria-estudo.svg'
import iconeLeitura from './arte/categoria-leitura.svg'
import iconeProjeto from './arte/categoria-projeto.svg'
import type { Cat } from './formato'

export { chamaAcesa, chamaApagada }

const AVATARES = [
  avatar01, avatar02, avatar03, avatar04, avatar05,
  avatar06, avatar07, avatar08, avatar09, avatar10,
  avatar11, avatar12, avatar13, avatar14, avatar15,
  avatar16, avatar17, avatar18, avatar19, avatar20,
]

/**
 * Um avatar por rank (20 WebP finais). O `Math.min` é uma trava: se o servidor um dia
 * devolver um rank além do 20º, a tela mostra o último avatar em vez de `undefined`.
 */
export const avatarDoRank = (indice: number): string => AVATARES[Math.min(indice, AVATARES.length - 1)]

export const CATS: {
  id: Cat
  api: 'ESTUDO' | 'LEITURA' | 'PROJETO'
  rotulo: string
  missao: string
  atributo: string
  dica: string
  icone: string
}[] = [
  { id: 'estudo', api: 'ESTUDO', rotulo: 'Estudo', missao: 'Estudar', atributo: 'Conhecimento', dica: 'Cursos, aulas e salas', icone: iconeEstudo },
  { id: 'leitura', api: 'LEITURA', rotulo: 'Leitura', missao: 'Ler', atributo: 'Sabedoria', dica: 'Livros e artigos de TI', icone: iconeLeitura },
  { id: 'projeto', api: 'PROJETO', rotulo: 'Projeto', missao: 'Projeto', atributo: 'Criação', dica: 'Avanço no que você constrói', icone: iconeProjeto },
]

export const catPorApi = (c: string) => CATS.find((x) => x.api === c) ?? CATS[0]