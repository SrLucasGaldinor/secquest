// Textos dos pop-ups (?), letra por letra do protótipo. Os números vêm do servidor.
import type { Ajuda } from './contexto'
import { plural } from './formato'

export const AJUDA_CATEGORIAS: Ajuda = {
  titulo: 'Categorias de atividade',
  paragrafos: [
    'Antes de iniciar uma atividade, escolha a categoria que combina com o que você vai fazer.',
    'Estudo: cursos, aulas e salas. O tempo vai para o atributo Conhecimento do seu herói.',
    'Leitura: livros e artigos de TI. O tempo vai para o atributo Sabedoria do seu herói.',
    'Projeto: avanço no que você constrói. O tempo vai para o atributo Criação do seu herói.',
    'O tempo registrado também conta para as missões do dia (Estudar, Ler e Projeto).',
  ],
}

export const ajudaDasMissoes = (circuitos: number, minimo: number, maximo: number): Ajuda => ({
  titulo: 'Bônus de circuitos do dia',
  paragrafos: [
    'Todo dia o app sorteia 3 missões, uma de cada tipo: Estudar, Ler e Projeto. Elas mudam a cada dia.',
    `Quando você conclui as 3 no mesmo dia, o dia fica perfeito e você ganha circuitos de bônus. Hoje o bônus é de ${circuitos} circuitos. Quanto mais difíceis as missões sorteadas, maior o bônus (de ${minimo} a ${maximo} circuitos).`,
    'Circuitos são a moeda da Loja: servem para comprar badges e bônus de XP (Megabit e Gigabit).',
  ],
})

export const ajudaDaSemana = (normal: number, alto: number, ofensivaDoAlto: number, limite: number, ofensiva: number): Ajuda => ({
  titulo: 'Compras na semana',
  paragrafos: [
    'Mostra quantos bônus de XP (Megabit e Gigabit) você já comprou nesta semana, em relação ao limite.',
    `O limite é de ${normal} compras por semana. Quando a sua ofensiva chega a ${ofensivaDoAlto} dias, o limite sobe para ${alto}.`,
    `Seu limite agora: ${limite} compras por semana (ofensiva de ${plural(ofensiva, 'dia', 'dias')}).`,
    'O contador zera toda segunda-feira.',
  ],
})

export function ajudaDoBonus(
  b: { nome: string; multiplicador: number; horas: number; ofensivaMinima: number },
  ofensiva: number,
): Ajuda {
  const nome = b.multiplicador === 2 ? 'Megabit' : 'Gigabit'
  const horas = plural(b.horas, 'hora', 'horas')
  const minutos = b.horas * 60
  return {
    titulo: b.nome,
    paragrafos: [
      `O ${nome} multiplica por ${b.multiplicador} o XP que você ganha com suas atividades. Ele vale para ${horas} de atividade registrada: nesse tempo, cada minuto rende ${b.multiplicador} XP em vez de 1.`,
      `Depois de comprado, ele entra na fila e passa a valer sozinho a partir da próxima atividade que você registrar. Se você tiver mais de um bônus, eles são usados na ordem em que foram comprados. Se a atividade terminar antes de completar ${horas}, o que sobrou continua valendo nas próximas.`,
      `Exemplo: ${horas} de atividade ${b.horas === 1 ? 'rende' : 'rendem'} ${minutos} XP normalmente. Com o ${nome}, você ganha mais ${minutos * (b.multiplicador - 1)} XP de bônus e fecha com ${minutos * b.multiplicador} XP.`,
      'O bônus vale só para o XP e o nível. As conquistas continuam contando apenas o tempo real que você dedicou.',
      ofensiva < b.ofensivaMinima
        ? `Para comprar, é preciso ter ${b.ofensivaMinima} dias de ofensiva. A sua é de ${plural(ofensiva, 'dia', 'dias')}.`
        : `Para comprar, é preciso ter ${b.ofensivaMinima} dias de ofensiva ou mais. A sua ofensiva atual já libera este item.`,
    ],
  }
}
