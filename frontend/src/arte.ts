import avatar01 from './arte/avatar-01.png'
import avatar02 from './arte/avatar-02.png'
import avatar03 from './arte/avatar-03.png'
import avatar04 from './arte/avatar-04.png'
import avatar05 from './arte/avatar-05.png'
import avatar06 from './arte/avatar-06.png'
import avatar07 from './arte/avatar-07.png'
import avatar08 from './arte/avatar-08.png'
import avatar09 from './arte/avatar-09.png'
import avatar10 from './arte/avatar-10.png'
import chamaAcesa from './arte/chama-acesa.svg'
import chamaApagada from './arte/chama-apagada.svg'
import iconeEstudo from './arte/categoria-estudo.svg'
import iconeLeitura from './arte/categoria-leitura.svg'
import iconeProjeto from './arte/categoria-projeto.svg'
import type { Cat } from './formato'

export { chamaAcesa, chamaApagada }

const AVATARES = [avatar01, avatar02, avatar03, avatar04, avatar05, avatar06, avatar07, avatar08, avatar09, avatar10]

/** Um avatar por rank. Os níveis acima do 10 mostram o avatar 10 até a arte dos outros ranks existir. */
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