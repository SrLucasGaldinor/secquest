// Gerado de referencia/conquistas-loja/manifesto-imagens.json: imagem de cada conquista e de cada badge.
// As imagens são provisórias (a arte final é da Etapa 05).
import imgChapeuBlackSvg from './loja/chapeu-black.svg'
import imgChapeuBlueSvg from './loja/chapeu-blue.svg'
import imgChapeuGraySvg from './loja/chapeu-gray.svg'
import imgChapeuGreenPng from './loja/chapeu-green.png'
import imgChapeuPurpleSvg from './loja/chapeu-purple.svg'
import imgChapeuRedSvg from './loja/chapeu-red.svg'
import imgChapeuWhiteSvg from './loja/chapeu-white.svg'
import imgFamiliaConPng from './loja/familia-con.png'
import imgFamiliaEstPng from './loja/familia-est.png'
import imgFamiliaLeiPng from './loja/familia-lei.png'
import imgFamiliaLojPng from './loja/familia-loj.png'
import imgFamiliaMisPng from './loja/familia-mis.png'
import imgFamiliaOfePng from './loja/familia-ofe.png'
import imgFamiliaPrjPng from './loja/familia-prj.png'
import imgFamiliaRegPng from './loja/familia-reg.png'
import imgFamiliaRnkPng from './loja/familia-rnk.png'
import imgFamiliaVolPng from './loja/familia-vol.png'
import imgIconeFinEstudoSvg from './loja/icone-finEstudo.svg'
import imgIconeFinLivroSvg from './loja/icone-finLivro.svg'
import imgIconeFinProj1Svg from './loja/icone-finProj1.svg'
import imgIconeFinProj5Svg from './loja/icone-finProj5.svg'
import imgIconeFirstSvg from './loja/icone-first.svg'
import imgIconeHat1Png from './loja/icone-hat1.png'
import imgIconeHatBlackSvg from './loja/icone-hatBlack.svg'
import imgIconeLevel10Svg from './loja/icone-level10.svg'
import imgIconeLevel5Svg from './loja/icone-level5.svg'
import imgIconeMarathonSvg from './loja/icone-marathon.svg'
import imgIconePerfect1Svg from './loja/icone-perfect1.svg'
import imgIconePerfect10Svg from './loja/icone-perfect10.svg'
import imgIconeProj10Svg from './loja/icone-proj10.svg'
import imgIconeProj50Svg from './loja/icone-proj50.svg'
import imgIconeRead10Svg from './loja/icone-read10.svg'
import imgIconeRead50Svg from './loja/icone-read50.svg'
import imgIconeRest1Svg from './loja/icone-rest1.svg'
import imgIconeSessions25Svg from './loja/icone-sessions25.svg'
import imgIconeStreak100Svg from './loja/icone-streak100.svg'
import imgIconeStreak30Svg from './loja/icone-streak30.svg'
import imgIconeStreak7Svg from './loja/icone-streak7.svg'
import imgIconeStudy10Svg from './loja/icone-study10.svg'
import imgIconeStudy100Svg from './loja/icone-study100.svg'
import imgIconeStudy50Svg from './loja/icone-study50.svg'
import imgIconeTotal100Svg from './loja/icone-total100.svg'
import imgIconeTrophySvg from './loja/icone-trophy.svg'
import imgRaridadeComumPng from './loja/raridade-comum.png'
import imgRaridadeEpicoPng from './loja/raridade-epico.png'
import imgRaridadeLendarioPng from './loja/raridade-lendario.png'
import imgRaridadeRaroPng from './loja/raridade-raro.png'

export const TROFEU = imgIconeTrophySvg

export const IMAGEM_DA_CONQUISTA: Record<string, string> = {
  first: imgIconeFirstSvg,
  multi: imgFamiliaRegPng,
  sessions25: imgIconeSessions25Svg,
  reboot: imgFamiliaRegPng,
  sessions100: imgFamiliaRegPng,
  marathon: imgIconeMarathonSvg,
  dayMax: imgFamiliaRegPng,
  overclock: imgFamiliaRegPng,
  sessions300: imgFamiliaRegPng,
  streak3: imgFamiliaOfePng,
  streak7: imgIconeStreak7Svg,
  streak14: imgFamiliaOfePng,
  streak30: imgIconeStreak30Svg,
  streak60: imgFamiliaOfePng,
  streak100: imgIconeStreak100Svg,
  streak365: imgFamiliaOfePng,
  study10: imgIconeStudy10Svg,
  study50: imgIconeStudy50Svg,
  study100: imgIconeStudy100Svg,
  study300: imgFamiliaEstPng,
  read10: imgIconeRead10Svg,
  pages500: imgFamiliaLeiPng,
  read50: imgIconeRead50Svg,
  read150: imgFamiliaLeiPng,
  proj10: imgIconeProj10Svg,
  proj50: imgIconeProj50Svg,
  proj150: imgFamiliaPrjPng,
  finEstudo: imgIconeFinEstudoSvg,
  finLivro: imgIconeFinLivroSvg,
  finProj1: imgIconeFinProj1Svg,
  finLivro5: imgFamiliaConPng,
  finProj5: imgIconeFinProj5Svg,
  killChain: imgFamiliaConPng,
  perfect1: imgIconePerfect1Svg,
  perfectRun2: imgFamiliaMisPng,
  perfect10: imgIconePerfect10Svg,
  perfect50: imgFamiliaMisPng,
  rest1: imgIconeRest1Svg,
  rest10: imgFamiliaVolPng,
  total100: imgIconeTotal100Svg,
  total500: imgFamiliaVolPng,
  total1337: imgFamiliaVolPng,
  rank5: imgIconeLevel5Svg,
  rank10: imgFamiliaRnkPng,
  rank15: imgFamiliaRnkPng,
  rank20: imgIconeLevel10Svg,
  hat1: imgIconeHat1Png,
  wardrobe: imgFamiliaLojPng,
  hatBlack: imgIconeHatBlackSvg,
  collection: imgIconeTrophySvg,
}

export const IMAGEM_DO_BADGE: Record<string, string> = {
  green: imgChapeuGreenPng,
  blue: imgChapeuBlueSvg,
  white: imgChapeuWhiteSvg,
  gray: imgChapeuGraySvg,
  red: imgChapeuRedSvg,
  purple: imgChapeuPurpleSvg,
  black: imgChapeuBlackSvg,
  cadeado: imgRaridadeComumPng,
  chave: imgRaridadeComumPng,
  terminal: imgRaridadeComumPng,
  pendrive: imgRaridadeComumPng,
  escudo: imgRaridadeComumPng,
  bug: imgRaridadeComumPng,
  firewall: imgRaridadeComumPng,
  digital: imgRaridadeComumPng,
  wifi: imgRaridadeRaroPng,
  placa: imgRaridadeRaroPng,
  servidor: imgRaridadeRaroPng,
  ctf: imgRaridadeRaroPng,
  honeypot: imgRaridadeRaroPng,
  osint: imgRaridadeRaroPng,
  radar: imgRaridadeRaroPng,
  cripto: imgRaridadeRaroPng,
  cofre: imgRaridadeEpicoPng,
  caveira: imgRaridadeEpicoPng,
  troia: imgRaridadeEpicoPng,
  chuva: imgRaridadeEpicoPng,
  mascara: imgRaridadeEpicoPng,
  dragao: imgRaridadeLendarioPng,
  root: imgRaridadeLendarioPng,
  bomba: imgRaridadeLendarioPng,
}
