// Imagem de cada conquista (50), de cada badge (31) e de cada bônus de XP (2): arte final em WebP, aprovada pelo Galdino.
// Origem, tamanhos e SHA-256 de cada arquivo: docs/arte/loja/manifesto-loja-final.json.
// O troféu continua sendo o SVG do protótipo.

import conquistaFirst from './loja/conquista-first.webp'
import conquistaMulti from './loja/conquista-multi.webp'
import conquistaSessions25 from './loja/conquista-sessions25.webp'
import conquistaReboot from './loja/conquista-reboot.webp'
import conquistaSessions100 from './loja/conquista-sessions100.webp'
import conquistaMarathon from './loja/conquista-marathon.webp'
import conquistaDayMax from './loja/conquista-dayMax.webp'
import conquistaOverclock from './loja/conquista-overclock.webp'
import conquistaSessions300 from './loja/conquista-sessions300.webp'
import conquistaStreak3 from './loja/conquista-streak3.webp'
import conquistaStreak7 from './loja/conquista-streak7.webp'
import conquistaStreak14 from './loja/conquista-streak14.webp'
import conquistaStreak30 from './loja/conquista-streak30.webp'
import conquistaStreak60 from './loja/conquista-streak60.webp'
import conquistaStreak100 from './loja/conquista-streak100.webp'
import conquistaStreak365 from './loja/conquista-streak365.webp'
import conquistaStudy10 from './loja/conquista-study10.webp'
import conquistaStudy50 from './loja/conquista-study50.webp'
import conquistaStudy100 from './loja/conquista-study100.webp'
import conquistaStudy300 from './loja/conquista-study300.webp'
import conquistaRead10 from './loja/conquista-read10.webp'
import conquistaPages500 from './loja/conquista-pages500.webp'
import conquistaRead50 from './loja/conquista-read50.webp'
import conquistaRead150 from './loja/conquista-read150.webp'
import conquistaProj10 from './loja/conquista-proj10.webp'
import conquistaProj50 from './loja/conquista-proj50.webp'
import conquistaProj150 from './loja/conquista-proj150.webp'
import conquistaFinEstudo from './loja/conquista-finEstudo.webp'
import conquistaFinLivro from './loja/conquista-finLivro.webp'
import conquistaFinProj1 from './loja/conquista-finProj1.webp'
import conquistaFinLivro5 from './loja/conquista-finLivro5.webp'
import conquistaFinProj5 from './loja/conquista-finProj5.webp'
import conquistaKillChain from './loja/conquista-killChain.webp'
import conquistaPerfect1 from './loja/conquista-perfect1.webp'
import conquistaPerfectRun2 from './loja/conquista-perfectRun2.webp'
import conquistaPerfect10 from './loja/conquista-perfect10.webp'
import conquistaPerfect50 from './loja/conquista-perfect50.webp'
import conquistaRest1 from './loja/conquista-rest1.webp'
import conquistaRest10 from './loja/conquista-rest10.webp'
import conquistaTotal100 from './loja/conquista-total100.webp'
import conquistaTotal500 from './loja/conquista-total500.webp'
import conquistaTotal1337 from './loja/conquista-total1337.webp'
import conquistaRank5 from './loja/conquista-rank5.webp'
import conquistaRank10 from './loja/conquista-rank10.webp'
import conquistaRank15 from './loja/conquista-rank15.webp'
import conquistaRank20 from './loja/conquista-rank20.webp'
import conquistaHat1 from './loja/conquista-hat1.webp'
import conquistaWardrobe from './loja/conquista-wardrobe.webp'
import conquistaHatBlack from './loja/conquista-hatBlack.webp'
import conquistaCollection from './loja/conquista-collection.webp'
import badgeGreen from './loja/badge-green.webp'
import badgeBlue from './loja/badge-blue.webp'
import badgeWhite from './loja/badge-white.webp'
import badgeGray from './loja/badge-gray.webp'
import badgeRed from './loja/badge-red.webp'
import badgePurple from './loja/badge-purple.webp'
import badgeBlack from './loja/badge-black.webp'
import badgeCadeado from './loja/badge-cadeado.webp'
import badgeChave from './loja/badge-chave.webp'
import badgeTerminal from './loja/badge-terminal.webp'
import badgePendrive from './loja/badge-pendrive.webp'
import badgeEscudo from './loja/badge-escudo.webp'
import badgeBug from './loja/badge-bug.webp'
import badgeFirewall from './loja/badge-firewall.webp'
import badgeDigital from './loja/badge-digital.webp'
import badgeWifi from './loja/badge-wifi.webp'
import badgePlaca from './loja/badge-placa.webp'
import badgeServidor from './loja/badge-servidor.webp'
import badgeCtf from './loja/badge-ctf.webp'
import badgeHoneypot from './loja/badge-honeypot.webp'
import badgeOsint from './loja/badge-osint.webp'
import badgeRadar from './loja/badge-radar.webp'
import badgeCripto from './loja/badge-cripto.webp'
import badgeCofre from './loja/badge-cofre.webp'
import badgeCaveira from './loja/badge-caveira.webp'
import badgeTroia from './loja/badge-troia.webp'
import badgeChuva from './loja/badge-chuva.webp'
import badgeMascara from './loja/badge-mascara.webp'
import badgeDragao from './loja/badge-dragao.webp'
import badgeRoot from './loja/badge-root.webp'
import badgeBomba from './loja/badge-bomba.webp'
import type { Bonus } from '../api/loja'
import bonusXpX2 from './loja/bonus-xp-x2.webp'
import bonusXpX3 from './loja/bonus-xp-x3.webp'
import imgIconeTrophySvg from './loja/icone-trophy.svg'

export const TROFEU = imgIconeTrophySvg

/**
 * A imagem do bônus de XP, pelo multiplicador (a duração de 1, 2 ou 3 horas não muda a arte).
 * Sem imagem reserva: se um multiplicador novo entrar em `Bonus`, o TypeScript acusa a chave que falta.
 */
export const IMAGEM_DO_BONUS: Record<Bonus['multiplicador'], string> = {
  2: bonusXpX2,
  3: bonusXpX3,
}

export const IMAGEM_DA_CONQUISTA: Record<string, string> = {
  first: conquistaFirst,
  multi: conquistaMulti,
  sessions25: conquistaSessions25,
  reboot: conquistaReboot,
  sessions100: conquistaSessions100,
  marathon: conquistaMarathon,
  dayMax: conquistaDayMax,
  overclock: conquistaOverclock,
  sessions300: conquistaSessions300,
  streak3: conquistaStreak3,
  streak7: conquistaStreak7,
  streak14: conquistaStreak14,
  streak30: conquistaStreak30,
  streak60: conquistaStreak60,
  streak100: conquistaStreak100,
  streak365: conquistaStreak365,
  study10: conquistaStudy10,
  study50: conquistaStudy50,
  study100: conquistaStudy100,
  study300: conquistaStudy300,
  read10: conquistaRead10,
  pages500: conquistaPages500,
  read50: conquistaRead50,
  read150: conquistaRead150,
  proj10: conquistaProj10,
  proj50: conquistaProj50,
  proj150: conquistaProj150,
  finEstudo: conquistaFinEstudo,
  finLivro: conquistaFinLivro,
  finProj1: conquistaFinProj1,
  finLivro5: conquistaFinLivro5,
  finProj5: conquistaFinProj5,
  killChain: conquistaKillChain,
  perfect1: conquistaPerfect1,
  perfectRun2: conquistaPerfectRun2,
  perfect10: conquistaPerfect10,
  perfect50: conquistaPerfect50,
  rest1: conquistaRest1,
  rest10: conquistaRest10,
  total100: conquistaTotal100,
  total500: conquistaTotal500,
  total1337: conquistaTotal1337,
  rank5: conquistaRank5,
  rank10: conquistaRank10,
  rank15: conquistaRank15,
  rank20: conquistaRank20,
  hat1: conquistaHat1,
  wardrobe: conquistaWardrobe,
  hatBlack: conquistaHatBlack,
  collection: conquistaCollection,
}

export const IMAGEM_DO_BADGE: Record<string, string> = {
  green: badgeGreen,
  blue: badgeBlue,
  white: badgeWhite,
  gray: badgeGray,
  red: badgeRed,
  purple: badgePurple,
  black: badgeBlack,
  cadeado: badgeCadeado,
  chave: badgeChave,
  terminal: badgeTerminal,
  pendrive: badgePendrive,
  escudo: badgeEscudo,
  bug: badgeBug,
  firewall: badgeFirewall,
  digital: badgeDigital,
  wifi: badgeWifi,
  placa: badgePlaca,
  servidor: badgeServidor,
  ctf: badgeCtf,
  honeypot: badgeHoneypot,
  osint: badgeOsint,
  radar: badgeRadar,
  cripto: badgeCripto,
  cofre: badgeCofre,
  caveira: badgeCaveira,
  troia: badgeTroia,
  chuva: badgeChuva,
  mascara: badgeMascara,
  dragao: badgeDragao,
  root: badgeRoot,
  bomba: badgeBomba,
}
