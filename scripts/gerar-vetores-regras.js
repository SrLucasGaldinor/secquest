// Gera, a partir do PROTÓTIPO (fonte da verdade), os vetores de teste da Etapa 04:
//   catalogo-loja-conquistas.json : badges, bônus de XP e as 50 conquistas (ids, nomes, descrições, preços, metas)
//   regras-cenarios.json          : históricos sintéticos e, para cada um, o que o protótipo calcula
//                                   (métricas das conquistas, XP, nível, dias perfeitos, circuitos, ofensiva)
// Uso: node gerar-vetores-regras.js <Main.dc.html> <pasta de saída>
// O código ORIGINAL do protótipo é executado (não reescrito). As constantes TEST_* viram 0
// (o app real não usa o bônus de teste nem o piso de ofensiva de teste).
const fs = require('fs');
const [,, arquivo, pasta] = process.argv;
let src = fs.readFileSync(arquivo, 'utf8');
function trecho(de, ate) {
  const i = src.indexOf(de), j = src.indexOf(ate, i + 1);
  if (i < 0 || j < 0) throw new Error('trecho do protótipo não encontrado: ' + de + ' .. ' + ate);
  return src.slice(i, j);
}
// Só o código puro do protótipo (constantes, missões, conquistas, ofensiva, XP, bônus). Nada de tela, arte ou semente de teste.
let codigo = [
  'const ICO = {}, ACF = {};   // a arte fica fora: aqui só importam as regras',
  trecho('const XP_CURVE', '// ---------- Badges'),
  trecho('// ---------- Badges', '// ---------- Ranks'),
  trecho('const CATS = [', 'function unitOf'),
  trecho('const ACHS = [', '// Data de desbloqueio'),
  trecho('function streakInfo', 'class Component extends DCLogic'),
].join('\n');
codigo = codigo.replace(/const TEST_XP_BONUS = \d+;/, 'const TEST_XP_BONUS = 0;')
  .replace(/const TEST_CIRCUITS_BONUS = \d+;/, 'const TEST_CIRCUITS_BONUS = 0;')
  .replace(/const TEST_STREAK_FLOOR = \d+;/, 'const TEST_STREAK_FLOOR = 0;');
if (!/TEST_XP_BONUS = 0;/.test(codigo) || !/TEST_CIRCUITS_BONUS = 0;/.test(codigo)) throw new Error('constantes de teste não zeradas');
codigo += '\nreturn { achMetrics, xpInfo, streakInfo, missionsFor, ACHS, BADGES, BADGE_GROUPS, BOOSTS, boostName, applyBoosts, CATS, ymd, addDays, MISSION, CIRCUITS_MIN, CIRCUITS_MAX, BOOST_WEEK_LIMIT, BOOST_WEEK_LIMIT_HIGH, BOOST_HIGH_STREAK, WEEKLY_LOCKS };';
const P = new Function(codigo)();

// ---------- catálogo ----------
const catalogo = {
  gerado_de: 'Main.dc.html (protótipo)',
  constantes: { CIRCUITS_MIN: P.CIRCUITS_MIN, CIRCUITS_MAX: P.CIRCUITS_MAX, MISSION: P.MISSION, BOOST_WEEK_LIMIT: P.BOOST_WEEK_LIMIT, BOOST_WEEK_LIMIT_HIGH: P.BOOST_WEEK_LIMIT_HIGH, BOOST_HIGH_STREAK: P.BOOST_HIGH_STREAK, WEEKLY_LOCKS: P.WEEKLY_LOCKS },
  grupos_de_badges: P.BADGE_GROUPS,
  badges: P.BADGES.map(h => ({ id: h.id, grupo: h.group, nome: h.name, preco: h.price })),
  bonus_de_xp: P.BOOSTS.map(x => ({ id: x.id, multiplicador: x.mult, horas: x.hours, preco: x.price, ofensiva_minima: x.minStreak, nome: P.boostName(x) })),
  conquistas: P.ACHS.map(x => ({ id: x.id, familia: x.fam, dificuldade: x.diff, metrica: x.key, meta: x.target, unidade: x.unit || null, formato: x.fmt || null, nome: x.name, descricao: x.desc })),
};
fs.writeFileSync(pasta + '/catalogo-loja-conquistas.json', JSON.stringify(catalogo, null, 1));

// ---------- cenários ----------
function mb(seed) { let s = seed >>> 0; return function () { s = (s + 0x6D2B79F5) | 0; let t = Math.imul(s ^ (s >>> 15), 1 | s); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }
const HOJE = '2027-03-15';
const hojeD = new Date(2027, 2, 15);
const dia = n => P.ymd(P.addDays(hojeD, -n));   // n dias atrás
const CATS = ['estudo', 'leitura', 'projeto'];
function cenario(nome, r, f) {
  const c = { nome, hoje: HOJE, sessoes: [], descansos: [], badges: [], concluidas: { estudo: 0, leitura: 0, projeto: 0 } };
  f(c, r);
  return c;
}
const S = (c, n, cat, min, pages, bonus) => c.sessoes.push({ data: dia(n), categoria: cat, minutos: min, paginas: pages || 0, bonus: bonus || 0 });
const cenarios = [];
cenarios.push(cenario('vazio', mb(1), () => {}));
cenarios.push(cenario('um registro hoje', mb(2), c => S(c, 0, 'estudo', 45)));
cenarios.push(cenario('30 dias seguidos, uma sessao por dia', mb(3), (c, r) => { for (let n = 0; n < 30; n++) S(c, n, CATS[Math.floor(r() * 3)], 20 + Math.floor(r() * 80), 0); }));
cenarios.push(cenario('120 dias com lacunas (reboots) e tres categorias', mb(4), (c, r) => {
  for (let n = 0; n < 120; n++) {
    if (n % 31 >= 20 && n % 31 <= 29) continue;          // lacunas de 10 dias
    const k = 1 + Math.floor(r() * 3);
    for (let i = 0; i < k; i++) { const cat = CATS[Math.floor(r() * 3)]; S(c, n, cat, 10 + Math.floor(r() * 120), cat === 'leitura' ? Math.floor(r() * 20) : 0); }
  }
}));
cenarios.push(cenario('dias perfeitos em sequencia e uma quebra', mb(5), (c, r) => {
  for (let n = 0; n < 40; n++) {
    if (n === 20) continue;                               // quebra a sequencia de dias perfeitos
    const m = P.missionsFor(dia(n));
    const perfeito = n % 7 !== 3;                         // alguns dias ficam incompletos
    S(c, n, 'estudo', m.estudo.target + (perfeito ? 0 : -m.estudo.target + 5));
    if (m.leitura.kind === 'pgs') S(c, n, 'leitura', 15, perfeito ? m.leitura.target : m.leitura.target - 1);
    else S(c, n, 'leitura', perfeito ? m.leitura.target : m.leitura.target - 1, 0);
    S(c, n, 'projeto', m.projeto.target);
  }
}));
cenarios.push(cenario('dia perfeito dividido em varias sessoes e meta exata', mb(6), c => {
  const m = P.missionsFor(dia(0));
  S(c, 0, 'estudo', Math.floor(m.estudo.target / 2)); S(c, 0, 'estudo', m.estudo.target - Math.floor(m.estudo.target / 2));
  if (m.leitura.kind === 'pgs') { S(c, 0, 'leitura', 10, m.leitura.target - 1); S(c, 0, 'leitura', 10, 1); } else S(c, 0, 'leitura', m.leitura.target);
  S(c, 0, 'projeto', m.projeto.target);
}));
cenarios.push(cenario('sessoes longas e dia de 6 horas', mb(7), c => { S(c, 10, 'estudo', 120); S(c, 9, 'projeto', 240); S(c, 8, 'estudo', 200); S(c, 8, 'leitura', 100); S(c, 8, 'projeto', 60, 0); S(c, 0, 'leitura', 119, 30); }));
cenarios.push(cenario('descansos dentro da sequencia', mb(8), (c, r) => {
  for (let n = 0; n < 70; n++) { if (n % 9 === 4) c.descansos.push(dia(n)); else S(c, n, CATS[n % 3], 30 + (n % 5) * 10, 0); }
}));
cenarios.push(cenario('descanso hoje sem registro', mb(9), c => { for (let n = 1; n < 12; n++) S(c, n, 'estudo', 40); c.descansos.push(dia(0)); }));
cenarios.push(cenario('bonus da loja eleva o nivel', mb(10), c => { for (let n = 0; n < 12; n++) S(c, n, 'estudo', 300, 0, 300); S(c, 0, 'projeto', 100, 0, 100); }));
cenarios.push(cenario('badges: 5, e depois todos, e o Black Hat', mb(11), c => { c.badges = ['green', 'blue', 'white', 'gray', 'red']; S(c, 0, 'estudo', 10); }));
cenarios.push(cenario('todos os badges', mb(12), c => { c.badges = P.BADGES.map(h => h.id); S(c, 0, 'estudo', 10); }));
cenarios.push(cenario('apenas o Black Hat', mb(13), c => { c.badges = ['black']; S(c, 0, 'estudo', 10); }));
cenarios.push(cenario('atividades concluidas (kill chain, 5 livros, 5 projetos)', mb(14), c => { c.concluidas = { estudo: 1, leitura: 5, projeto: 5 }; S(c, 0, 'estudo', 10); }));
cenarios.push(cenario('so livros e projetos concluidos (sem kill chain)', mb(15), c => { c.concluidas = { estudo: 0, leitura: 2, projeto: 2 }; S(c, 0, 'estudo', 10); }));
cenarios.push(cenario('paginas lidas passam de 500', mb(16), c => { for (let n = 0; n < 30; n++) S(c, n, 'leitura', 25, 17); }));
cenarios.push(cenario('historico longo: 400 dias, tres sessoes por dia', mb(17), (c, r) => {
  for (let n = 0; n < 400; n++) { for (const cat of CATS) S(c, n, cat, 55 + Math.floor(r() * 30), cat === 'leitura' ? 10 : 0); }
  c.concluidas = { estudo: 3, leitura: 1, projeto: 1 };
}));
cenarios.push(cenario('historico com sequencia quebrada e 3 anos de intervalo', mb(18), (c, r) => {
  for (let n = 400; n < 460; n++) S(c, n, 'estudo', 60);
  for (let n = 0; n < 8; n++) S(c, n, 'projeto', 45);
}));

const saida = cenarios.map(c => {
  const hoje = hojeD;
  const entries = c.sessoes.map((s, i) => ({ id: 'e' + i, date: s.data, cat: s.categoria, minutes: s.minutos, pages: s.paginas, bonus: s.bonus }));
  const acts = [];
  for (const cat of CATS) for (let i = 0; i < c.concluidas[cat]; i++) acts.push({ cat, finished: true });
  const st = { entries, acts, rest: c.descansos, owned: c.badges };
  const am = P.achMetrics(st, hoje);
  const xp = P.xpInfo(entries);
  const si = P.streakInfo(entries, c.descansos, hoje);
  const desbloqueadas = P.ACHS.filter(x => am[x.key] >= x.target).map(x => x.id);
  return {
    nome: c.nome, hoje: c.hoje, sessoes: c.sessoes, descansos: c.descansos, badges: c.badges, concluidas: c.concluidas,
    esperado: {
      metricas: am,
      xp: { total: xp.total, nivel: xp.level, noNivel: xp.into, doNivel: xp.need, diasPerfeitos: xp.perfect, maiorSequenciaDePerfeitos: xp.perfectRun, circuitosGanhos: xp.circuitsEarned },
      ofensiva: { atual: si.streak, melhor: si.best, registrouHoje: si.loggedToday, descansoHoje: si.restToday },
      conquistasDesbloqueadas: desbloqueadas,
    },
  };
});
fs.writeFileSync(pasta + '/regras-cenarios.json', JSON.stringify({ gerado_de: 'Main.dc.html (protótipo)', observacao: 'TEST_* zerados. Metricas: chaves de achMetrics do protótipo (sessions, maxSess, best, estudoMin, leituraMin, projetoMin, totalMin, pages, dayMax, multi, reboots, finEstudo, finLeitura, finProjeto, killChain, perfect, perfectRun, rest, level, hats, black).', cenarios: saida }, null, 0));
console.log('badges', catalogo.badges.length, 'bonus', catalogo.bonus_de_xp.length, 'conquistas', catalogo.conquistas.length, 'cenarios', saida.length);
saida.forEach(s => console.log(s.nome.padEnd(62), 'sess', String(s.sessoes.length).padStart(4), 'perf', s.esperado.xp.diasPerfeitos, 'circ', s.esperado.xp.circuitosGanhos, 'nivel', s.esperado.xp.nivel, 'best', s.esperado.ofensiva.melhor, 'ach', s.esperado.conquistasDesbloqueadas.length));
